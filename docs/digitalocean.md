# DigitalOcean: setting up a NixOS droplet by hand

A step-by-step guide to the manual path: from an empty DigitalOcean account to
a NixOS droplet serving sites over HTTPS. It is what was done for
`fra1-01` (stoating.com, zacharyrslade.com), written so it can be followed
for any droplet.

The NixOS configuration lives in the
[nixos repo](https://github.com/stoating/nixos) under
`modules/hosts/digital-ocean/`:

- `common/hardware.nix`: DO virtualisation module, disk layout (disko),
  networking defaults. Shared by every droplet.
- `common/configuration.nix`: SSH, users, nix, nginx, ACME, sops. Shared.
- `hosts.json`: one entry per droplet, data only: its domain, static
  address, prefix and gateway. `hosts.nix` builds each droplet's
  `nixosConfigurations.<host>` and `deploy.nodes.<host>` (deploy-rs) from it.
- `<host>/configuration.nix` (optional): which sites run there
  (`web-apps.instances`), as `nixosModules.<host>-configuration`.

There are three ways to get a droplet, all ending in the same NixOS system:

| Way | Where | Section |
|---|---|---|
| **From GitHub** (recommended once set up) | two runs of `provision.yml` in the nixos repo, with a pull request between them | [2c](#2c-from-github-the-provision-workflow) |
| **From your machine** | flow-bucket's `nixos-provision` flow, `bb flow-run` | [2b](#2b-from-your-machine-the-nixos-provision-flow) |
| **By hand** | the commands below, one by one: what the flow does, spelled out | [3–9](#3-create-the-droplet-by-hand) |

Later flows (`nixos-deploy`, `dns`) take over more of the day-to-day; each
step says whether it stays manual.

### Using this for your own site

Everything here is public and meant to be reused: you need your own
DigitalOcean account, domain and nixos flake, and you can call our
flow-bucket workflows directly (pinned to a commit) instead of copying them.

1. **A domain whose DNS is on DigitalOcean** (Networking → Domains → add it,
   then point the registrar's nameservers at `ns1/ns2/ns3.digitalocean.com`).
2. **A nixos flake laid out like ours**: copy `modules/hosts/digital-ocean/`
   (`common/`, `hosts.json` with `{}` in it, `hosts.nix`) and
   `modules/deploy.nix`, with the inputs they use (`disko`, `sops-nix`,
   `deploy-rs`; see our `flake.nix`). Then change what is ours:
   - `common/configuration.nix`: the admin's SSH key (`zack = "ssh-ed25519 ..."`),
     the ACME e-mail, and the CI key (step 2c.2).
   - the `:domain` your hosts use, and for provisioning the `:region` (and `:fallback-regions`): flow-bucket has no
     defaults for them; ours (`stoating.com`, fra1, else ams3) are in the nixos repo's `ci.edn`s. Set yours there
     (and in your local configs).
3. **Your sites**, as `web-apps.instances` in `modules/hosts/digital-ocean/<host>/configuration.nix`
   (see `fra1-01`'s).
4. **One of the ways above.** From GitHub needs the one-time setup in 2c;
   from your machine needs 0–2 and 2b.

What the flow decides for you (flow-bucket's `config/nixos-provision.edn`,
each overridable in your config): region `fra1`, else `ams3`; created at
`s-1vcpu-1gb` ($6/mo, 25 GB disk), grown to `s-1vcpu-2gb` for the install
and shrunk back; Ubuntu 24.04 as the starting image; tag `nixos`.

> **Never commit tokens or private keys.** CI reads the deploy target from
> the `DEPLOY_HOST` environment variable. The droplet's public IP does
> appear in `hosts.json` (static networking, step 6); that is
> acceptable only because its DNS name publishes the same address.

Placeholders used below: `<host>` (e.g. `fra1-01`), `<droplet-ip>`,
`<gateway>`, `<prefix>`, `<domain>` (e.g. `stoating.com`).

## 0. Prerequisites

- A workstation with Nix (flakes enabled). Tools used: `doctl`, `ssh-keygen`,
  `ssh-to-age`, `nixos-anywhere`, `deploy-rs`, `dig`. On NixOS without
  installing: `nix shell nixpkgs#<tool>`.
- A NixOS flake with the files listed above (copy them from the nixos repo).
- A domain whose DNS you control.

## 1. API token for doctl (manual, once)

DigitalOcean → **API → Tokens → Generate New Token**

- Name: what it is for, e.g. `doctl-laptop`
- Expiration: 30–90 days
- Scopes: **Custom**, not full access
  - `domain`: create, read, update, delete
  - `droplet`: create, read, update, delete
  - `ssh_key`: create, read

```sh
doctl auth init          # paste the token; it is stored in ~/.config/doctl
doctl account get        # check
```

Revoke the token when it is no longer needed. CI gets its **own** token
later (GitHub environment secret `DO_TOKEN`).

## 2. SSH key for droplets (manual, once per workstation)

Droplets accept only a passphrase-protected key, separate from any everyday
key:

```sh
ssh-keygen -t ed25519 -a 100 -f ~/.ssh/id_ed25519_protected -C "<workstation>-protected"
doctl compute ssh-key import <workstation>-protected \
  --public-key-file ~/.ssh/id_ed25519_protected.pub
doctl compute ssh-key list          # note the ID
```

- Store the private key file and its passphrase in a password manager.
- Put the public key line (without the comment) into
  `common/configuration.nix` for the `admin` and `deploy` users.
- `-a 100` makes guessing the passphrase of a stolen key file slower.
- An SSH agent unlocks the key once per session (`ssh-add -l` lists it).

SSH client config, so `ssh <host>` uses this key and nothing else:

```
Host <host> <host>.<domain>
  HostName <host>.<domain>
  User admin
  IdentityFile ~/.ssh/id_ed25519_protected
  IdentitiesOnly yes
```

## 2b. From your machine: the `nixos-provision` flow

flow-bucket's `nixos-provision` flow does steps 3–9 from the nixos repo.
A full run on a throwaway droplet (`ams3-99`, 2027-01-01) passed: create
at 1 GB, grow to 2 GB, install, verify, shrink back, all automatic. The
manual steps below stay as the reference for what it does. It needs steps
0–2 done (doctl logged in, an SSH key in DigitalOcean).

```sh
cd ~/nixos
export DIGITALOCEAN_TOKEN="$(doctl auth token)"
# one config per host: .github/flow/nixos-provision/<host>.edn
#   {:host "<host>" :ssh-key "framework-secure" :identity "~/.ssh/id_ed25519_protected"}
bb --config ~/code/dev/flow-bucket/bb.edn flow-run nixos-provision .github/flow/nixos-provision/<host>.edn
#   01-05: checks, creates the droplet, host key, hosts.json (staged), flake check + build; then pauses
git diff --staged                                      # read it
bb --config ~/code/dev/flow-bucket/bb.edn flow-run nixos-provision --from nixos-provision/06-dns
#   06-10: A record, grow to 2 GB (CPU/RAM only) + install, verify (pinned host key), back to 1 GB, delete the key folder
```

Run it inside flow-bucket's devenv shell (it has ssh, rsync, sops,
ssh-to-age, bb). Gotchas:
- The DO SSH key for `~/.ssh/id_ed25519_protected` is named
  **`framework-secure`** (MD5 `07:8d:83:…:89:bc`). Stage 01 checks the
  `:identity`'s `.pub` is that key.
- **fra1 still offers no `s-1vcpu-1gb` or `s-1vcpu-2gb` to new droplets**
  (checked again 2027-01-01). Our region is fra1 (`:region` in the nixos
  repo's `ci.edn`) and falls back to ams3 (`:fallback-regions`) while fra1 lacks either size; stage 01 says so.
- **Create at 1 GB, never at 2 GB.** A droplet's disk comes from the plan it
  is created with (`s-1vcpu-2gb`: 50 GB) and never shrinks, so one created
  at 2 GB can never go back to the 1 GB plan (25 GB). The flow creates at
  `s-1vcpu-1gb` (25 GB), grows to `s-1vcpu-2gb` CPU/RAM-only for the
  installer (stage 07), and shrinks back (stage 09). Found when the first
  test droplet, `ams3-99`, was created at 2 GB with 50 GB (2027-01-01).
- A failed run deletes nothing: the droplet stays and costs money. Go on
  with `--from <the failed stage>`; an install that failed after kexec:
  `--from nixos-provision/07-install disko install reboot`. A new run with
  the same name needs `--overrides '{:adopt true}'`.
- A host with a `secrets/<host>.yaml` needs its recipient in `.sops.yaml`
  by hand: stage 04 stops and prints the lines to add.
- The run writes its context to `target/flow/context.edn` in the nixos
  repo (ignored by git).

- How much a run prints is `:logging`: `:standard` (the default),
  `:traced` (a `-->`/`<--` line for every function it goes through) or
  `:full` (debug: those with short args and returns). For one run:
  `--overrides '{:logging :traced}'`.

## 2c. From GitHub: the `provision` workflow

The nixos repo's `.github/workflows/provision.yml` calls flow-bucket's
reusable `nixos-provision.yml`. A new host takes two runs, with a pull
request between them, because its address is only known once the droplet
exists and `hosts.json` must hold it before the install:

1. **`part: prepare`**: checks, creates the droplet (**it costs money from
   here**: $6/mo), writes its address into `hosts.json` on the branch
   `provision/<host>`, and opens a pull request. Nothing is installed.
2. **You read and merge the pull request.** (Closing it instead leaves the
   droplet running: delete it in the dashboard.)
3. **`part: install`**, same host: from `main`, it adopts that droplet,
   makes its SSH host key, sets the A record `<host>.<domain>`, installs
   NixOS (erasing the droplet, about 15 minutes), checks it, and shrinks it
   to 1 GB.

Both runs wait for your approval before they start (the `production`
environment). A host with secrets (`secrets/<host>.yaml`) can't be
provisioned from GitHub yet: its host key is made in the install run, after
`.sops.yaml` would have needed its recipient. Use 2b for such a host.

### One-time setup

Do these once per nixos repo. The repositories are public, so the secrets
live only in a protected environment, and nothing secret is ever committed.

**2c.1. A DigitalOcean token for CI.** Dashboard → API → Tokens →
Generate New Token → *Custom scopes*, no longer than you want to keep it
(90 days is fine; note the date). Give it only what the flow uses:
- `account`: read
- `droplet`: create, read, update (their actions: power, resize)
- `tag`: create, read (a droplet is created with its tags, `nixos`; without
  `tag:create` the create fails with 403 "missing the required permission
  tag:create")
- `ssh_key`: read
- `domain`: create, read, update (the A record)
- `regions`, `sizes`: read, where listed
- and what the dashboard adds for droplet create: `image`, `actions`,
  `snapshot`, `vpc`: read

**No delete**: the flow never deletes anything. Copy the token: you add it
to GitHub in 2c.3 and never need it again.

**2c.2. An SSH key for CI, with no passphrase** (nobody is there to type
one). It lets root into the new droplet before the install, and the
`deploy` user in afterwards, to check it:

```sh
ssh-keygen -t ed25519 -N '' -C ci-provision -f ~/.ssh/id_ed25519_ci-provision
doctl compute ssh-key import ci-provision --public-key-file ~/.ssh/id_ed25519_ci-provision.pub
cat ~/.ssh/id_ed25519_ci-provision.pub
```

Add that public key to `deploy` in the nixos repo's
`modules/hosts/digital-ocean/common/configuration.nix`:

```nix
let
  zack = "ssh-ed25519 AAAA...";        # the admin's key
  ci   = "ssh-ed25519 AAAA... ci-provision";
in {
  ...
  users.users.deploy.openssh.authorizedKeys.keys = [ zack ci ];
```

Commit and push it (new hosts are built from `main`, so they get it), and
deploy it to existing hosts if CI should reach them too
(`fb nix deploy <host>`). `deploy` has sudo, as deploy-rs needs: treat this
key like a root key. Keep the private file off shared machines; after 2c.3
you can delete it (`rm ~/.ssh/id_ed25519_ci-provision`): GitHub holds the
only copy CI needs, and a new key is easy to make.

The DigitalOcean key's name must match `:ssh-key` in
`.github/flow/nixos-provision/ci.edn` (`ci-provision`).

**2c.3. The `production` environment** in the nixos repo on GitHub:
Settings → Environments → New environment `production`:
- *Required reviewers*: you. Every run waits for your approval.
- *Deployment branches and tags*: *Selected branches*, `main` only.
- *Environment secrets*:
  - `DO_TOKEN`: the token from 2c.1.
  - `PROVISION_SSH_KEY`: the **private** key from 2c.2. **Store it from
    the file, not by pasting it in the web form**: a paste can change its
    line breaks or ends, and the install then fails at its first login with
    `Load key ".../key": error in libcrypto` (it changes nothing; store the
    key again and re-run):

    ```sh
    gh secret set PROVISION_SSH_KEY --env production -R <owner>/<nixos-repo> < ~/.ssh/id_ed25519_ci-provision
    ```

**2c.4. Let the workflow open pull requests.** Settings → Actions →
General → *Workflow permissions*: tick **Allow GitHub Actions to create and
approve pull requests**. (Without it the prepare run fails at its last
step, with the droplet made and the branch pushed: tick it and run prepare
again; it opens the pull request for the same droplet.)

**2c.5. Pin flow-bucket.** `provision.yml` calls
`stoating/flow-bucket/.github/workflows/nixos-provision.yml@FLOW_BUCKET_COMMIT`:
replace `FLOW_BUCKET_COMMIT` with a flow-bucket commit (the full SHA, from
its commit list on GitHub) and commit that. Pinned, no later push to
flow-bucket can reach your secrets; move the pin on purpose, after reading
what changed.

### Running it

1. GitHub → the nixos repo → Actions → **Provision a host** → *Run
   workflow*: `host` e.g. `fra1-02`, `part` **prepare** → *Run*.
2. Approve it (the run waits: *Review deployments* → `production` →
   *Approve and deploy*). It takes about a minute, and ends with a link to
   the pull request.
3. Read the pull request (one new entry in `hosts.json`) and merge it.
4. *Run workflow* again: the same `host`, `part` **install**. Approve it. It
   takes about 15 minutes. Its log ends with the host key, the age
   recipient and what the droplet costs.
5. From then on: `fb nix deploy <host>` (or the `nixos-deploy` flow, once
   it exists).

Notes:
- **The logs are public** (public repository): they show the droplet's
  address and the host's public key, which DNS and `hosts.json` publish
  anyway. Tokens and keys show as `<redacted>`. Keep `:logging :standard`
  in `ci.edn`.
- **The pull request's own checks don't run**: GitHub starts no workflows
  for a pull request opened with a run's own token. (The repo has no PR
  checks today; if you add some, the fix is a GitHub App or personal token.)
- **Name the host for where it lands.** While fra1 offers no small sizes
  the flow falls back to ams3 and says so: a host called `fra1-02` would
  end up in ams3. Check stage 01's log in the prepare run, or set
  `:fallback-regions []` in `ci.edn` to stop rather than fall back.
- **An existing host is safe from a mistaken install run.** Before it
  resizes or erases anything, the install checks that root can log in to
  the droplet: only a fresh Ubuntu droplet lets root in, NixOS refuses it.
  Run `install` for `fra1-01` by mistake and it stops there, changing
  nothing.
- **A failed run deletes nothing**, and says which stage failed and why.
  - *prepare*: run it again. It goes on with the droplet it made, pushes the
    branch again, and opens the pull request, or finds the one it opened.
  - *install*, failed before NixOS rebooted (stages 01–07): run it again.
    It adopts the droplet and installs from the start; Ubuntu still lets
    root in.
  - *install*, failed after (08 verify, 09 shrink): NixOS is installed and
    refuses root, so don't run it again. Look at the log, log in as
    `deploy` with the CI key (`ssh -i <key> deploy@<droplet-ip>`), and
    finish by hand: §9 for the shrink.

## 3. Create the droplet by hand

**Create it at 1 GB, grow it to 2 GB (CPU and RAM only) for the install,
then shrink back to 1 GB (step 9).** The NixOS installer runs entirely in
RAM; on a 1 GB droplet (961 MiB usable) it runs out of memory while
downloading packages, and the droplet stops responding. But the disk comes
from the plan the droplet is *created* with and never shrinks: created at
2 GB it has 50 GB and can never return to the 1 GB plan (25 GB).

```sh
doctl compute droplet create <host> \
  --region fra1 --size s-1vcpu-1gb --image ubuntu-24-04-x64 \
  --ssh-keys <ssh-key-id> --enable-monitoring --wait \
  --format ID,Name,PublicIPv4,Status
doctl compute droplet-action power-off <id> --wait
doctl compute droplet-action resize <id> --size s-1vcpu-2gb --wait   # no --resize-disk: keeps 25 GB
doctl compute droplet-action power-on <id> --wait
```

Ubuntu is only a starting point: the install replaces it.

Budget: 1 GB (`s-1vcpu-1gb`) is $6/month, 2 GB (`s-1vcpu-2gb`) $12/month,
billed hourly. Never go above 2 GB; use 2 GB only temporarily.

Check the machine matches the disk layout (BIOS boot, disk `/dev/vda`):

```sh
ssh root@<droplet-ip> '[ -d /sys/firmware/efi ] && echo UEFI || echo BIOS; lsblk -d'
```

## 4. Note the network settings

**DigitalOcean has no DHCP for the public interface.** Ubuntu configures the
network from droplet metadata; NixOS needs the values written into its
configuration, or the installed system boots without network and is
unreachable.

```sh
doctl compute droplet get <host> -o json \
  | jq '.[0].networks.v4[] | select(.type == "public")'
```

Note `ip_address`, `netmask` (255.255.240.0 → prefix 20), and `gateway`.

## 5. DNS records (manual now; `dns` flow later)

```sh
doctl compute domain records create <domain> \
  --record-type A --record-name <host> --record-data <droplet-ip> --record-ttl 300
doctl compute domain records create <domain> \
  --record-type A --record-name staging --record-data <droplet-ip> --record-ttl 300
```

- `<host>.<domain>`: the name SSH, deploy-rs and CI connect to.
- `staging.<domain>`: where a site runs on the new droplet before cutover.
- TTL 300 on anything that will be switched, so a cutover or rollback takes
  minutes.

A domain whose DNS is elsewhere gets its staging record there.
(zacharyrslade.com is on Vercel DNS until its migration.) Check that the
zone allows Let's Encrypt: either no CAA records, or one with
`0 issue "letsencrypt.org"`:

```sh
dig +short CAA <domain>
```

### If nothing sends mail from the domain

Say so, which makes spoofing it harder:

```sh
doctl compute domain records create <domain> \
  --record-type TXT --record-name @ --record-data 'v=spf1 -all'
doctl compute domain records create <domain> \
  --record-type TXT --record-name _dmarc --record-data 'v=DMARC1; p=reject;'
```

## 6. Host configuration

Add the droplet to `modules/hosts/digital-ocean/hosts.json`. The values come
from `fb digitalocean droplet ipv4 <id>` (or step 5's `ip_address`, `netmask`
as a prefix, `gateway`):

```json
"<host>": {
  "domain": "<domain>",
  "address": "<droplet-ip>",
  "prefixLength": <prefix>,
  "gateway": "<gateway>"
}
```

`hosts.nix` turns that into the host name, the static address on `eth0`, the
default route and the `deploy.nodes` entry. What the host runs goes in
`modules/hosts/digital-ocean/<host>/configuration.nix`, as
`flake.nixosModules.<host>-configuration` (`web-apps.instances`); a host
without one runs no sites. `git add` both: the flake only sees tracked files.

The shared files already handle the rest:

- `common/hardware.nix` uses classic interface names (`eth0` public, `eth1`
  VPC). It formats the root partition by path (`/dev/vda2`), because in the
  installer the `/dev/disk/by-partlabel/...` link appears too late and
  formatting fails.
- `common/configuration.nix` turns off DHCP. It sets DO's DNS resolvers
  (`67.207.67.2`, `67.207.67.3`) with Quad9 (`9.9.9.9`) as fallback.

Then check it builds:

```sh
nix flake check
nix build .#nixosConfigurations.<host>.config.system.build.toplevel
```

New files must be `git add`ed first (the flake only sees tracked files).

## 7. Host key and secrets recipient (before the install)

Generate the droplet's SSH host key on the workstation, so its fingerprint
and its sops (age) recipient are known before it ever boots:

```sh
mkdir -p -m 700 /tmp/<host>-files/etc/ssh
ssh-keygen -t ed25519 -N '' -C <host> -f /tmp/<host>-files/etc/ssh/ssh_host_ed25519_key
ssh-to-age -i /tmp/<host>-files/etc/ssh/ssh_host_ed25519_key.pub
```

- Add the printed `age1…` recipient to `.sops.yaml` in the nixos repo.
- Add the public key to `~/.ssh/known_hosts`:
  `echo "<host>.<domain> $(cut -d' ' -f1,2 /tmp/<host>-files/etc/ssh/ssh_host_ed25519_key.pub)" >> ~/.ssh/known_hosts`

## 8. Install NixOS by hand

From the nixos repo. **This erases the droplet's disk.**

```sh
nixos-anywhere --flake .#<host> \
  --extra-files /tmp/<host>-files \
  --ssh-option UserKnownHostsFile=/tmp/<host>-known_hosts \
  --ssh-option StrictHostKeyChecking=accept-new \
  root@<droplet-ip>
```

- The separate known-hosts file keeps the throwaway Ubuntu and installer
  host keys out of `~/.ssh/known_hosts`.
- Phases: kexec (installer in RAM) → disko (partition, format) → upload
  system → install → reboot. With a fast cache this takes about 10 minutes.
- If it fails after the kexec phase, the installer is still running; retry
  only the rest with `--phases disko,install,reboot`.
- If the droplet becomes unreachable after the reboot, its networking is
  wrong (step 6). Rebuild it to Ubuntu
  (`doctl compute droplet-action rebuild <id> --image ubuntu-24-04-x64 --wait`),
  fix the config, and install again.

When it is up, delete the local host key copy: `rm -rf /tmp/<host>-files`.

## 9. Check it, then shrink to 1 GB

```sh
ssh <host> 'hostname; systemctl is-system-running; systemctl --failed'
curl -I https://staging.<domain>          # certificate + placeholder page
```

Shrink back. Until you do, you pay the full 2 GB price: keeping the disk at
25 GB does not make the 2 GB plan cheaper. A resize keeps the 25 GB disk and
stays reversible. Never pick a disk resize, which cannot be undone. (In the
dashboard this is the checked box "Downscale anytime by keeping the storage
size fixed"; doctl does it by default unless `--resize-disk` is given.)

```sh
doctl compute droplet-action power-off <id> --wait
doctl compute droplet-action resize <id> --size s-1vcpu-1gb --wait
doctl compute droplet-action power-on <id> --wait
```

## 10. Day-to-day: deploying configuration changes

Change the host's configuration in the nixos repo, commit, push, then deploy
it. deploy-rs activates the new system with **magic rollback**: if it breaks
SSH or networking, the host goes back to the old system by itself.

**From GitHub** (`.github/workflows/deploy.yml`, flow-bucket's
`nixos-deploy`): Actions → **Deploy a host** → *Run workflow*, `node` e.g.
`fra1-01`. Two jobs, each waiting for your approval in `production`:

1. **check**: builds the host's system and shows what deploying it would
   change (`--dry-activate`: which services start, stop or restart).
   Nothing changes on the host. Read it in the job's log.
2. **deploy**, once you approve it: deploys, then checks the host runs the
   new system, systemd is healthy, and its sites (`:sites`) answer.

It uses the setup from 2c (the `production` environment; the CI key in
`PROVISION_SSH_KEY`, let in as `deploy`), plus, in
`.github/flow/nixos-deploy/ci.edn`:
- `:host-keys`: each host's SSH host key, **pinned**: the flow accepts no
  other. It's public; commit it. A new host's is printed by provision's
  last stage ("its host key: ..."); for an older one, take it from a source
  you trust (`ssh-keyscan -t ed25519 <host>.<domain>` from a network you
  trust, or the DigitalOcean console).
- `:sites`: what must answer 2xx after a deploy.

### When a deploy went wrong: rolling back

Each host keeps its last 5 systems ("generations") on disk and in its boot
menu. From the fastest fix to the last resort:

1. **Automatic (magic rollback):** a deploy whose new system breaks SSH or
   networking is undone by the host itself within seconds; the deploy job
   fails and says the old system still runs. Nothing to do.
2. **Roll back from GitHub:** **Deploy a host** with `rollback`:
   **previous**. The same two jobs: *check* finds the generation before the
   current one on the host and shows what switching to it would change;
   *deploy* switches to it (it's already on the host: nothing is built, about
   a minute) and checks it as after a deploy. Then **revert the bad commit**
   in git: the rollback doesn't change git, and the next deploy would bring
   the bad config back. (No magic rollback here: that system ran before.)
   From your machine: `--overrides '{... :rollback true}'`, or a number for
   a specific generation (`nix-env -p /nix/var/nix/profiles/system
   --list-generations` on the host lists them).
3. **Revert and redeploy:** `git revert <commit> && git push`, then **Deploy
   a host**. Git stays the truth; the dry run shows the revert first.
4. **It won't boot:** DigitalOcean dashboard → the droplet → **Recovery
   Console**, reboot, and pick an older NixOS generation in the GRUB menu.
   Then 3.
5. **The droplet is lost:** provision it again (2c) from the flake; only
   data under `/var/lib` isn't in the flake (no backups yet: they'd cost
   money).

**previous** is the generation numbered just below the current one, not
"whatever ran before": after one rollback, previous is one further back
still (rolling back twice goes two generations back, it doesn't toggle).
Check the numbers in the check job's log ("its generations: ..."), and for a
specific one use a number from your machine.

Mind what a rollback takes away: rolling back past the deploy that added a
key (the CI key in `deploy`'s authorized keys, say) removes it again, and
the workflow can then no longer reach the host; redeploy `main` from your
machine to bring it back.

A host only accepts the CI key once a deploy has put it in `deploy`'s
authorized keys: hosts provisioned after 2c.2 have it; for an older host
(`fra1-01`), deploy once from your machine first.

**From your machine**, the same flow with your own key (in flow-bucket's
devenv shell; pauses after the dry run):

```sh
cd ~/nixos
bb --config ~/code/dev/flow-bucket/bb.edn flow-run nixos-deploy .github/flow/nixos-deploy/ci.edn <host> \
   --overrides '{:identity "~/.ssh/id_ed25519_protected" :key-source nil}'
# read the dry run, then:
bb --config ~/code/dev/flow-bucket/bb.edn flow-run nixos-deploy --from nixos-deploy/04-deploy
```

Or plain deploy-rs, and an admin login:

```sh
ssh <host>                                          # admin login
nix run --inputs-from . deploy-rs -- .#<host>       # deploy NixOS changes
```

## 10b. App releases: the `release` user and its key (once)

The apps' deploys (stoating-around's `deploy.yml`, flow-bucket's `app-deploy` flow) log in as `release`, which
may only write `/var/lib/<app>/releases` and `sudo systemctl restart app-<app>.service`.

1. The key: `ssh-keygen -t ed25519 -N "" -C ci-release -f ~/.ssh/id_ed25519_release` (no passphrase: CI uses it).
   Done 2027-01-02.
2. Its public half in the nixos repo (`modules/hosts/digital-ocean/common/configuration.nix`,
   `web-apps.releaseKeys`), deployed to each host (section 10).
3. Its private half in the stoating-around repository's `production` environment as `RELEASE_SSH_KEY`
   (Settings > Environments > production; require your approval, allow only main). Back the file up (KeePassXC),
   or make a new pair when it's lost.
4. Check: `ssh -i ~/.ssh/id_ed25519_release release@fra1-01.stoating.com -- sudo -n -l systemctl restart
   app-stoating.service` prints the command.

Gotcha: sudo matches a rule's command by the path as typed. NixOS writes `${pkgs.systemd}/bin/systemctl` (a store
path that changes with each systemd update), while `release`'s PATH finds `/run/current-system/sw/bin/systemctl`:
a rule with only the store path refuses `sudo systemctl ...`. web-apps allows both.

## 11. Retire an old droplet (manual, after cutover)

1. Point the domain's A record at the new droplet; wait a few days.
2. Snapshot the old droplet:
   `doctl compute droplet-action snapshot <id> --snapshot-name <name>-final --wait`
3. Destroy it: `doctl compute droplet delete <id>`.
4. Remove its SSH key from DigitalOcean if nothing else uses it, and delete
   the old deploy secrets.
5. Delete the snapshot after a few weeks.

## Notes on registrars

stoating.com, zacharyrslade.com and weekendpaintcrew.com are registered
through Vercel. Removing a site from Vercel means deleting the *project*
only; keep the account, or transfer the domains away first, or the
registrations are lost.
