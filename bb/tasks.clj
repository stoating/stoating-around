(ns tasks
  "What bb.edn's tasks run, written for babashka rather than a shell, so they work the same on macOS, Linux and WSL."
  (:require [babashka.fs :as fs]
            [babashka.process :as p]))

(def backend-nrepl-port 7888)
(def frontend-nrepl-port 9000)
(def http-port 3010)
(def zrs-nrepl-port 7889)
(def zrs-http-port 3020)
(def portfolio-http-port 3030)

(defn- port-in-use?
  [port]
  (try
    (.close (java.net.ServerSocket. port))
    false
    (catch java.io.IOException _ true)))

(defn- refuse-if-taken!
  [port what]
  (when (port-in-use? port)
    (binding [*out* *err*]
      (println (str "Port " port " (" what ") is in use: is it running already? Stop it first.")))
    (System/exit 1)))

(defn- run-command!
  "Runs `command` in the foreground, with the terminal; exits with its code when it fails."
  [command & [extra-env]]
  (let [{:keys [exit]} @(p/process command {:inherit true :extra-env (or extra-env {})})]
    (when-not (zero? exit)
      (System/exit exit))))

(defn clojure
  "clojure with `args`."
  [& args]
  (run-command! (into ["clojure"] args)))

(defn- javafx-env
  "JavaFX's libraries, for FlowStorm's window (devenv sets JAVAFX_LIBS on Linux; macOS needs none)."
  []
  (if-let [libs (not-empty (System/getenv "JAVAFX_LIBS"))]
    {"LD_LIBRARY_PATH" libs}
    {}))

(defn backend
  []
  (refuse-if-taken! backend-nrepl-port "the backend nREPL")
  (refuse-if-taken! http-port "the backend's HTTP server")
  (run-command! ["clojure" "-J-Dstoating.autostart=true" "-M:dev:test:+stoating:storm" "--port" (str backend-nrepl-port)]))

(defn- npm-install!
  "The dev tools' npm packages (package.json: snabbdom, for Portfolio), when node_modules lacks them."
  []
  (when-not (fs/exists? "node_modules/snabbdom")
    (run-command! ["npm" "ci" "--no-audit" "--no-fund"])))

(defn frontend
  []
  (npm-install!)
  (refuse-if-taken! frontend-nrepl-port "shadow-cljs's nREPL")
  (refuse-if-taken! portfolio-http-port "Portfolio")
  (run-command! ["clojure" "-M:cljs:dev:test:portfolio:storm-cljs" "-m" "shadow.cljs.devtools.cli"
                 "watch" "app" "portfolio" "zrs"]))

(defn zrs
  []
  (refuse-if-taken! zrs-nrepl-port "the zacharyrslade nREPL")
  (refuse-if-taken! zrs-http-port "the zacharyrslade dev server")
  (run-command! ["clojure" "-J-Dstoating.autostart=true" "-M:dev:test:+zrs:storm" "--port" (str zrs-nrepl-port)]))

(defn debugger
  [kind]
  (let [args (case kind
               :clj [":port" (str backend-nrepl-port) ":repl-type" ":nrepl"]
               :zrs [":port" (str zrs-nrepl-port) ":repl-type" ":nrepl"]
               :cljs [":port" (str frontend-nrepl-port) ":repl-type" ":shadow" ":build-id" ":app"])]
    (run-command! (into ["clojure" "-X:storm-ui"] args) (javafx-env))))

(def ^:private sources
  ["components" "bases" "projects" "development" "bb" "build.clj"])

(defn lint
  []
  (run-command! (into ["clj-kondo" "--lint"] (filter fs/exists? sources))))

(defn cljfmt
  [command]
  (run-command! (into ["clojure" "-M:cljfmt" command] (filter fs/exists? sources))))

(defn clean
  []
  (doseq [path ["target" ".cpcache" ".shadow-cljs" "bases/stoating-frontend/resources/public/js"]]
    (when (fs/exists? path)
      (println "deleting" path)
      (fs/delete-tree path))))
