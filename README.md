# stoating-around

Just stoating around: a public [Polylith](https://polylith.gitbook.io/poly) workspace of Clojure and
ClojureScript, with two sites in it.

- **stoating.com**: a full-stack demo app. Clojure backend (Integrant, reitit, Jetty, [Datomic
  Local](https://docs.datomic.com/datomic-local.html)) serving a ClojureScript single-page app
  ([Replicant](https://replicant.fun), [Nexus](https://github.com/cjohansen/nexus),
  [shadow-cljs](https://github.com/thheller/shadow-cljs)).
- **zacharyrslade.com**: a static site, rendered from the same UI building blocks at build time.

## Getting started

You need [devenv](https://devenv.sh) (macOS, Linux, or Windows with WSL2).

```sh
devenv shell                 # or: direnv allow
devenv up backend frontend   # stoating: the backend REPL and the app watcher, http://localhost:3010
devenv up zrs                # zacharyrslade: its REPL and dev server, http://localhost:3020
bb tasks                     # everything else: tests, checks, builds, debugging
```

- The backend REPL listens on nREPL port 7888; `(start!)`, `(stop!)`, `(restart!)` in `user`.
- Code and CSS changes appear in the open page as you save, without a reload.
- `bb test` runs every test, `bb ci` everything CI checks.
- `bb debug:clj` / `bb debug:cljs` open [FlowStorm](https://www.flow-storm.org), which records every call.
- Coding agents connect to the REPL through [clojure-mcp](https://github.com/bhauman/clojure-mcp): list yours in
  `devenv.local.nix` (see `devenv.local.nix.example`).

How it fits together, and how to add to it: [AGENTS.md](AGENTS.md). Running the servers:
[docs/digitalocean.md](docs/digitalocean.md).

## License

See [LICENSE](LICENSE).
