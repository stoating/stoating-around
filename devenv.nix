{ pkgs, lib, config, ... }:

let
  unfree = import pkgs.path { config.allowUnfree = true; system = pkgs.stdenv.hostPlatform.system; };

  # The coding agents a developer can choose, and the package of each. Keep the names in step with `agents` in
  # bb/agent_config.clj.
  agentPackages = {
    claude = unfree.claude-code;
    codex = pkgs.codex;
    copilot = unfree.github-copilot-cli;
    gemini = pkgs.gemini-cli;
  };

  agents = config.agents;
  usesAgents = agents != [ ];

  # FlowStorm's debugger is a JavaFX window: on Linux (and WSL, with WSLg) JavaFX needs these libraries; macOS
  # draws it natively and needs none.
  javaFxLibs =
    if pkgs.stdenv.hostPlatform.isLinux
    then lib.makeLibraryPath (with pkgs; [
      glib gtk3 libGL libxxf86vm libxtst libx11 libxext libxrender libxi freetype fontconfig zlib pango cairo
      at-spi2-core
    ])
    else "";
in {
  # Each developer picks their agents in devenv.local.nix (not committed; see devenv.local.nix.example). The shell
  # then installs them and connects each one to clojure-mcp, the :mcp alias in deps.edn, which finds the nREPL
  # through .nrepl-port.
  options.agents = lib.mkOption {
    type = lib.types.listOf (lib.types.enum (lib.attrNames agentPackages));
    default = [ ];
    example = [ "claude" "codex" ];
    description = "Coding agents to install and connect to clojure-mcp.";
  };

  config = {
    claude.code.enable = lib.elem "claude" agents;
    # No servers here, so devenv leaves .mcp.json to agent-config.
    claude.code.mcpServers = { };

    # A .env file is optional and each developer's own (not committed): loaded when there is one.
    dotenv.enable = builtins.pathExists ./.env;

    env.GREET = "stoating-around";
    env.JAVAFX_LIBS = javaFxLibs;

    # clojure itself comes from languages.clojure (built on the JDK below)
    packages = with pkgs; [
      babashka
      bash
      clj-kondo
      curl
      git
      lsof
      nodejs_24 # shadow-cljs's :test build runs in Node
      ripgrep
    ] ++ map (agent: agentPackages.${agent}) agents;

    languages.clojure.enable = true;
    languages.clojure.jdk.package = pkgs.jdk25;
    languages.java.enable = true;
    languages.java.jdk.package = pkgs.jdk25;

    # The dev processes, per project: stoating is backend + frontend (`devenv up backend frontend`), zacharyrslade
    # is zrs (`devenv up zrs`). Plain `devenv up` runs all three; .nrepl-port (what clojure-mcp connects to) is then
    # whichever REPL started last.
    processes.backend.exec = "bb backend";
    processes.frontend.exec = "bb frontend";
    processes.zrs.exec = "bb zrs";

    scripts = {
      agent-config.exec = "bb --config \"$DEVENV_ROOT/bb.edn\" agent-config \"$@\"";
    };

    enterShell = ''
      # The repository's git hooks (.githooks/: pre-commit formats and lints, pre-push checks and tests).
      if [ -z "''${CI:-}" ]; then
        git config core.hooksPath .githooks
      fi
      echo ""
      echo "Entered $GREET dev environment"
      echo ""
      echo "  devenv up backend frontend   stoating: the backend REPL (http://localhost:3010, nREPL 7888) and the app watcher"
      echo "  devenv up zrs                zacharyrslade: its REPL and dev server (http://localhost:3020, nREPL 7889)"
      echo "  bb tasks                     everything else: tests, checks, builds, FlowStorm (bb debug:clj|cljs|zrs)"
      echo "  agent-config <agent> ...   connect claude, codex, copilot or gemini to clojure-mcp"
      echo ""
    '' + (if usesAgents then ''
      echo "Agents (devenv.local.nix): ${lib.concatStringsSep ", " agents}"
      agent-config ${lib.escapeShellArgs agents}
      echo ""
      # Warm clojure-mcp's deps once so the first MCP launch isn't a slow clone.
      if [ -z "''${CI:-}" ] && ! grep -qs clojure-mcp .cpcache/*.cp; then
        clojure -A:mcp -P >/dev/null 2>&1 || echo "warning: could not prefetch clojure-mcp deps"
      fi
    '' else ''
      echo "No coding agents chosen: see devenv.local.nix.example"
      echo ""
    '');
  };
}
