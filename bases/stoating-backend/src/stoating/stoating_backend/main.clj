(ns stoating.stoating-backend.main
  "The jar's entry point: java -jar stoating.jar starts the :prod system (STOATING_PROFILE picks another) and runs
   until the JVM is stopped."
  (:require [stoating.stoating-backend.system :as system])
  (:gen-class))

(defn -main
  [& _args]
  (let [profile (keyword (or (System/getenv "STOATING_PROFILE") "prod"))
        running (system/start profile)]
    (.addShutdownHook (Runtime/getRuntime) (Thread. ^Runnable (fn [] (system/stop running))))
    (println (str "stoating (" (name profile) ") on port " (system/port running)))
    @(promise)))
