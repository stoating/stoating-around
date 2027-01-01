(ns dev.system
  "The backend in the REPL: start, stop, restart, and the running system's parts. (start!) serves stoating on
   http://localhost:3010 with the :dev profile (Datomic on disk in .data/datomic), and live CSS (dev.css)."
  (:require [dev.css :as css]
            [stoating.stoating-backend.system :as system]))

(defonce ^{:doc "The running system, or nil."} running nil)

(defn start!
  []
  (when-not running
    (alter-var-root #'running (constantly (system/start :dev)))
    (css/start!)
    (println (str "stoating on http://localhost:" (system/port running))))
  :started)

(defn stop!
  []
  (when running
    (css/stop!)
    (system/stop running)
    (alter-var-root #'running (constantly nil)))
  :stopped)

(defn restart!
  "Stops the system, reloads nothing, and starts it again: after changing a route or the config, re-evaluate the
   namespace first (or use clojure-mcp's eval), then restart!."
  []
  (stop!)
  (start!))

(defn conn
  "The running system's Datomic connection."
  []
  (:stoating/db running))
