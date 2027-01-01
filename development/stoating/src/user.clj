(ns user
  "The REPL's starting point. bb backend starts it with the system running (-Dstoating.autostart=true).

   (start!) (stop!) (restart!)      the backend, http://localhost:3010
   (portal!)                        Portal (https://github.com/djblue/portal): tap> anything to look at it
   (db/q '[:find ...] (db/db (conn))) query the running Datomic

   FlowStorm: bb backend runs on ClojureStorm, so every stoating.* call is recorded; bb debug:clj opens the
   debugger on it."
  (:require [dev.system :as system]))

(defn start! [] (system/start!))
(defn stop! [] (system/stop!))
(defn restart! [] (system/restart!))
(defn conn [] (system/conn))

(defn portal!
  "Opens Portal and sends every tap> there."
  []
  (let [open (requiring-resolve 'portal.api/open)
        submit (requiring-resolve 'portal.api/submit)]
    (add-tap submit)
    (open)))

(when (= "true" (System/getProperty "stoating.autostart"))
  (future
    (try
      (start!)
      (catch Throwable t
        (binding [*out* *err*]
          (println "Backend autostart failed:" (ex-message t))
          (println "  because:" (ex-message (last (take-while some? (iterate ex-cause t))))))))))

(comment
  (start!)
  (restart!)
  (portal!)
  (tap> {:hello "world"})
  (require '[stoating.db.interface :as db])
  (db/q '[:find ?id ?v :where [?c :counter/id ?id] [?c :counter/value ?v]] (db/db (conn))))
