(ns user
  "The zacharyrslade REPL's starting point. bb zrs starts it with the dev server running (-Dstoating.autostart=true).

   (start!) (stop!) (restart!)      the dev server, http://localhost:3020: pages rendered per request
   (portal!)                        Portal (https://github.com/djblue/portal): tap> anything to look at it

   After changing a view or the content, re-evaluate its namespace (or (require 'ns :reload)) and refresh the page.
   FlowStorm: bb zrs runs on ClojureStorm; bb debug:zrs opens the debugger on it."
  (:require [dev.zrs :as zrs]))

(defn start! [] (zrs/start!))
(defn stop! [] (zrs/stop!))
(defn restart! [] (zrs/restart!))

(defn portal!
  "Opens Portal and sends every tap> there."
  []
  (let [open (requiring-resolve 'portal.api/open)
        submit (requiring-resolve 'portal.api/submit)]
    (add-tap submit)
    (open)))

(when (= "true" (System/getProperty "stoating.autostart"))
  (try
    (start!)
    (catch Throwable t
      (binding [*out* *err*]
        (println "zacharyrslade autostart failed:" (ex-message t))))))

(comment
  (start!)
  (restart!)
  (portal!)
  (require 'stoating.zrs-site.views :reload))
