# AGENTS.md

Notes for AI agents (and humans) working on this repository.

## What this is

A public [Polylith](https://polylith.gitbook.io/poly) workspace of Clojure and ClojureScript: examples of what
belongs in a Polylith project, and the code behind two sites.

- **stoating** (`projects/stoating`): stoating.com, a full-stack app: a Clojure backend (Integrant, reitit, Jetty,
  Datomic Local) serving a ClojureScript single-page app (Replicant, Nexus, shadow-cljs). One jar.
- **zacharyrslade** (`projects/zacharyrslade`): zacharyrslade.com, a static site rendered from Clojure at build
  time. Files, no process.

It is meant to grow: more demos, more sites, later quote-assistant's bricks. Keep every component generic and
behind its interface, so a new project is a new combination of bricks, not new plumbing.

The repository is public: never commit a secret, a private key or a personal detail. Secrets come from the
environment (`#secret #env NAME` in a config), and print as `<redacted>`.

## Layout

```
workspace.edn            Polylith: top namespace stoating, dialects clj + cljs, the projects
deps.edn                 the development project: every brick (:dev) and its tests (:test), a profile per
                         project for its REPL helpers (:+stoating, :+zrs), the ClojureScript toolchain
                         (:cljs), Portfolio's scenes (:portfolio), and the tools' aliases (:nrepl, :storm,
                         :storm-cljs, :storm-ui, :mcp, :poly, :build, :cljfmt)
shadow-cljs.edn          the ClojureScript builds: :app (the browser app), :portfolio (every brick's scenes), :test
                         (cljs/cljc tests in Node)
package.json             npm packages for the dev tools only (snabbdom, for Portfolio)
bb.edn, bb/              the tasks (bb tasks lists them), written for babashka: the same on macOS, Linux and WSL
.githooks/               the git hooks (pre-commit, pre-push), thin wrappers over bb/hooks.clj
build.clj                the deployable builds (tools.build): uber-stoating, site-zrs
devenv.nix, devenv.lock  the dev environment: JDK 25, Clojure, babashka, Node, clj-kondo; the coding agents
components/              generic building blocks, each behind stoating.<name>.interface:
  config                 Aero configs per profile, with #secret (clj)
  secret                 a value that prints as <redacted> (cljc)
  db                     Datomic Local: connect, schema, transact, query, history; temp-conn for tests (clj)
  http                   reitit routes to a Ring handler, security headers, static files, SPA fallback; Jetty (clj)
  styles                 CSS from data (Garden): a theme as CSS variables, base rules, dark mode (clj)
  ui                     page building blocks as Replicant hiccup, rendered in the browser or to HTML (cljc)
  dispatch               a single-page app's loop: store, Nexus actions and effects, Replicant mount (cljc)
bases/                   what a project runs, wiring components together:
  stoating-backend       the Integrant system (db, http), the API routes, the schema, the jar's main
  stoating-frontend      the browser app: actions (cljc), views (cljc), core (cljs), index.html
  zrs-site               the static site: content (cljc, EN/DE side by side), views (cljc), its stylesheet, icons
                         and shapes, images (resources/zrs_site/public), the generator
  zrs-frontend           the static site's one script: the stoats on its canvas (shadow's :zrs build)
projects/                what is deployed: stoating (jar), zacharyrslade (static files)
development/<project>/src  each project's REPL helpers (its own user namespace):
  stoating               user (start!, stop!, portal!), dev.system, dev.css (live CSS)
  portfolio              dev.portfolio (Portfolio's runner), dev.portfolio-css (the scenes' CSS)
  zrs                    user (start!, stop!, portal!), dev.zrs (a dev server rendering per request)
.github/                 CI and deploys: flow-bucket's checks, app-deploy and dns flows; their configs in .github/flow/
```

## The rules that keep it growable

- **A brick uses another only through its `interface` namespace** (`stoating.db.interface`, never
  `stoating.db.core`). `bb check` (poly check) enforces it.
- **Components are generic.** Nothing in `db` knows stoating's schema; nothing in `http` knows its routes; nothing
  in `ui` knows its text. The app brings those as data. When a component needs to know an app's concept, the
  concept belongs in a base (or in a new, narrower component).
- **Bases are thin wiring**: config → system → routes → handlers, state → actions → views. Logic that another
  project could use moves down into a component.
- **cljc wherever it can be.** Views, actions, content and `ui` are cljc: they run and test on the JVM (the REPL,
  poly test) as well as in the browser (shadow's Node tests), and render to HTML at build time. Only what touches
  the DOM or `js/` is cljs (`dispatch`'s `mount!`, the frontend's `core`).
- **Portfolio first.** Every UI element is built as a component (usually in `ui`, generic) with its
  [Portfolio](https://github.com/cjohansen/portfolio) scenes, and checked there, before a page uses it. An app's views
  get scenes too, one per state worth seeing. See "Portfolio" below.
- **Data over code.** Schema, routes, themes, content and actions are data; functions transform them.
- **Each project lists exactly its bricks.** `projects/zacharyrslade` has no database and no HTTP server; a build
  reads only its project's `deps.edn`, so a missing brick fails the build (and `poly test`, which runs each project
  on its own classpath), not production. The development project has every brick, as Polylith intends: the REPL
  doesn't catch a missing one, the build and the tests do.
- **Profiles are for what would clash on the classpath** (Polylith's rule): here, each project's `user` namespace.
  Bricks don't go in profiles unless two implement the same interface.
- **Datomic schema only grows**: add attributes, never change or remove one in place (history stays readable).

### Adding a component

1. `components/<name>/deps.edn` with its own dependencies, `src/stoating/<name>/interface.clj(c|s)` (the public
   functions, each with a docstring, delegating to `core` or more namespaces beside it), and
   `test/stoating/<name>/interface_test.clj(c)`.
2. In the root `deps.edn`: `stoating/<name> {:local/root "components/<name>"}` under `:dev`, and its `test` folder
   under `:test`.
3. In each project that uses it: `projects/<project>/deps.edn`.
4. `bb check` and `bb test`.

A base is the same, under `bases/`. A new project gets `projects/<name>/deps.edn`, a profile (`:+<name>`, with
`development/<name>/src` for its `user` namespace and REPL helpers) and a `bb` task to run its REPL.

## How the stoating app works

**Backend** (`bases/stoating-backend`): `system` is an Integrant system: `:stoating/db` (a Datomic Local
connection, `schema/schema` ensured at start) and `:stoating/http` (Jetty serving `api/routes`). Its values come
from `resources/stoating/config.edn` per profile: `:dev` (Datomic in `.data/datomic`, port 3010), `:test`
(in-memory, a free port), `:prod` (`/var/lib/stoating/data/datomic`, the one folder the service may write; `PORT`; `STOATING_DATOMIC_DIR` overrides). A route
is reitit data; a handler is a function of the system's parts (`deps`) and the request. `/app.css` is generated
from `stylesheet` (the theme and stoating's own rules, Garden data): once at start in production, on every request
in dev. No CSS build step. `/healthz` is for monitoring and deploys.

**Frontend** (`bases/stoating-frontend`): one store (`core/store`, an atom), `actions/actions` (pure functions:
state and args in, actions out), `views/app` (state in, hiccup out), mounted by `dispatch/mount!`, which renders on
every change and sends every DOM event's actions through Nexus. Effects do the side effects: the standard ones
(`:store/assoc-in`, `:store/dissoc`, `:http/get-json`, `:log/console`) are in `dispatch`; an app adds its own.
`^:dev/after-load reload!` remounts after a hot reload, keeping the state.

In a view, an event is data: `{:on {:click [[:counter/inc]]}}`, or `(ui/button {:actions [[:counter/inc]]})`.
Placeholders read the event: `[[:name/typed [:event.target/value]]]`.

**Static site** (`bases/zrs-site`): `content` is the text per language, `views` the pages (cljc, the same `ui`
blocks), `build` renders each language to `index.html` (English at `/`, German at `/de/`) and writes `app.css`.

## The REPL

Every REPL has every brick (`:dev`, `:test`); the project's profile adds its `user` namespace and REPL helpers, so
one project's REPL runs at a time (or both, on their own ports). Enter the dev environment (`devenv shell`, or direnv
with `.envrc`), then:

- **stoating**: `devenv up backend frontend` runs `bb backend` (the backend REPL, system started) and `bb frontend`
  (the shadow-cljs watcher). Open http://localhost:3010.
- **zacharyrslade**: `devenv up zrs` runs `bb zrs`: its REPL (nREPL **7889**) with a dev server on
  http://localhost:3020 rendering the pages and `/app.css` per request. Re-evaluate a view or the content and
  refresh. `user` there has `(start!)`, `(stop!)`, `(restart!)`, `(portal!)`.
- Plain `devenv up` runs all three. Each REPL writes `.nrepl-port`, so clojure-mcp connects to whichever started
  last.
- **Backend REPL**: nREPL on port **7888** (also in `.nrepl-port`), on ClojureStorm, CIDER middleware loaded.
  In `user`: `(start!)`, `(stop!)`, `(restart!)`, `(conn)` (the Datomic connection), `(portal!)`.
  After changing a namespace, re-evaluate it (or `(require 'ns :reload)`); after changing the system's wiring,
  `(restart!)`.
- **ClojureScript REPL**: shadow-cljs's nREPL on port **9000** (`.shadow-cljs/nrepl.port`); in it,
  `(shadow.cljs.devtools.api/repl :app)` talks to the open browser tab.
- `bb nrepl` is a plain nREPL with every brick, nothing started, no FlowStorm and no project's `user` namespace.
- shadow-cljs runs on `:cljs`, `:dev` and `:test`, without a profile, so it doesn't load a project's `user` namespace
  (and with it the backend).

### Portfolio

`bb frontend` watches the Portfolio build beside the app: **http://localhost:3030**. A brick's scenes live in its
`scenes/` folder, in `*-scenes` namespaces (cljs, `portfolio.replicant/defscene`): `components/ui/scenes`,
`bases/stoating-frontend/scenes`, `bases/zrs-site/scenes`. deps.edn's `:portfolio` alias lists each folder: add a new brick's there. Scenes
aren't part of any project, so no build ships them.

- Everything updates live. Saving a scene or a brick's cljs/cljc re-renders it. The scenes' CSS is `/app.css` there,
  written by a build hook (`development/portfolio/src/dev/portfolio_css.clj`): stoating.styles' defaults and base
  rules, then each app's theme under a class, which Portfolio's background menu switches (stoating, stoating dark,
  zacharyrslade; `shadow-cljs.edn`). The hook watches the stylesheets' folders with shadow's own file watcher, so
  saving a stylesheet restyles the open scene in place (the build's `:watch-dir`), whether or not a backend runs.
- A scene's actions aren't dispatched: they go to Portfolio's taps panel and the console (`dev.portfolio`).
- Portfolio's UI needs the npm package snabbdom (`package.json`, dev only); `bb frontend` installs it when missing.

### Live CSS

With both dev processes running, changing a stylesheet restyles the open page in place: no reload, the app's
state kept. Save a file in `components/styles/src` or `stoating_backend/stylesheet.clj`, or evaluate a def of
either in the REPL. `dev.css` (started by `(start!)`) reloads the namespace, writes the CSS to
`target/dev-css/app.css`, and shadow-cljs (`:watch-dir`) tells the page to fetch `/app.css` again. It runs in
the backend's JVM, so nothing is compiled or started per change. A stylesheet that fails prints `css: ...` in the
backend's output and leaves the page as it was.

### Coding agents: clojure-mcp

[clojure-mcp](https://github.com/bhauman/clojure-mcp) lets an agent evaluate code in the running REPL, edit
Clojure structurally, and read the dependencies. It is pinned in `deps.edn` (`:mcp`, run as `clojure -X:mcp`) and
finds the nREPL through `.nrepl-port`, so start a project's REPL (`bb backend`, `bb zrs`, or `devenv up ...`) first.

Each developer connects their own agents: list them in `devenv.local.nix` (copy `devenv.local.nix.example`; not
committed), and the shell installs them and writes their MCP config on entry. Or run `agent-config claude codex`
(also `copilot`, `gemini`) by hand. No agent config is committed.

For an agent: prefer the REPL to reading code. Evaluate a function on real data, query the running Datomic
(`(db/q '[...] (db/db (user/conn)))`), dispatch actions against a store in the JVM (the frontend's actions and
`dispatch` are cljc), render a view to a string (`replicant.string/render`). Then change the file, re-evaluate,
and run the brick's tests.

## Debugging

- **FlowStorm** ([flow-storm.org](https://www.flow-storm.org)) records every `stoating.*` function call, with its
  arguments and results, to step through afterwards. `bb backend` runs on ClojureStorm and `bb frontend` on
  ClojureScriptStorm, so recording is always on. `bb debug:clj` opens the debugger on the backend, `bb debug:zrs` on
  the zacharyrslade REPL, `bb debug:cljs` on the browser app (the app open in a tab). ClojureStorm's and ClojureScriptStorm's versions in `deps.edn` must
  match Clojure's and ClojureScript's: change them together.
- **Portal** ([djblue/portal](https://github.com/djblue/portal)): `(portal!)` in the backend REPL opens it, and
  every `tap>` shows there.
- The backend logs through slf4j-simple to stderr (`resources/simplelogger.properties`).

## Checks

- `bb test`: every test: the bricks' on the JVM (`bb test:clj`, poly), the cljs/cljc ones in Node (`bb test:cljs`),
  and `bb/`'s (`bb test:bb`).
- `bb check` (poly check), `bb lint` (clj-kondo), `bb fmt` / `bb fmt:check` (cljfmt).
- **Git hooks** (`.githooks/`; devenv's shell sets `core.hooksPath`, or `bb hooks:install`): pre-commit formats the
  staged Clojure files and stages them again, then lints them (a staged file that also has unstaged changes is
  refused, so nothing unstaged slips in); pre-push runs `bb check` and `bb test`. The logic is `bb/hooks.clj`;
  `--no-verify` skips a hook.
- `bb ci` runs what CI runs: check, lint, fmt:check, test. CI (`.github/workflows/checks.yml`) runs the same list
  (`.github/flow/checks.edn`) with flow-bucket's checks flow, on every push to main and pull request.
- A test goes next to its brick (`test/stoating/<brick>/..._test.clj(c|s)`). cljc tests run in both runtimes.
  Database tests use `db/temp-conn` (in memory, one per test); system tests use the `:test` profile.

## Builds

- `bb build:stoating`: `target/stoating/stoating.jar`: the app compiled for release (shadow), then the backend
  from `projects/stoating/deps.edn`, AOT-compiled main. `java -jar stoating.jar` runs the `:prod` profile;
  `STOATING_PROFILE`, `PORT` and `STOATING_DATOMIC_DIR` change it.
- `bb build:zrs`: `target/zacharyrslade/`: the static site, from `projects/zacharyrslade/deps.edn`.

## Deploying

`.github/workflows/deploy.yml` (Actions > Deploy, by hand: a project, and `rollback: no | previous`) runs
flow-bucket's `app-deploy` flow with `.github/flow/<project>/app-deploy.edn`, onto fra1-01, where the nixos repo's
`web-apps.instances` declares both sites:

1. **build** (no secret): the project's tests (`poly test project:<project> :all`), then its artifact (the jar, or the
   site's folder).
2. **release** (after your approval in the `production` environment): logs in as the host's `release` user (key
   `RELEASE_SSH_KEY`, host key pinned), sends the artifact to `/var/lib/<app>/releases/<sha12>/`, points `current`
   at it and `previous` at the release it replaced, restarts a jar's `app-<app>` service, and waits for the health
   check (`/healthz`; the site's page, containing `/app.css`). When that fails, the old release is made current
   again and the job fails. The newest 5 releases stay.

`rollback: previous` swaps current and previous, building nothing.

The apps' DNS records are `.github/flow/dns/<domain>.edn`, applied by `.github/workflows/dns.yml` (flow-bucket's `dns`
flow: a plan job, then an apply job, each approved in `production`, which holds `DO_TOKEN`). Only the records named
there are touched; a host's own record (`fra1-01.stoating.com`) belongs to the nixos repository. From your machine, the same flow with your copy of
the release key: the command is in each config's header.

## Platforms

The dev environment is [devenv](https://devenv.sh) (Nix): the same tools at the same versions on macOS, Linux and
Windows through WSL2. Tasks are babashka, not shell scripts. FlowStorm's debugger is a JavaFX window: on Linux and
WSL (with WSLg) devenv provides its libraries (`JAVAFX_LIBS`); macOS needs none. Nothing here needs a browser
binary: the cljs tests run in Node.

## Working on it

- Versions are pinned: Maven versions in `deps.edn` files, git deps by sha, devenv by `devenv.lock`. CI's Java
  and Clojure CLI versions come from flow-bucket's defaults (`:tools`).
- Formatting is cljfmt's (`.cljfmt.edn`), lint is clj-kondo's (`.clj-kondo/config.edn`): `bb fmt` before
  committing.
- Commits use the noreply identity set in this repository's git config. Nothing is committed unless asked.
