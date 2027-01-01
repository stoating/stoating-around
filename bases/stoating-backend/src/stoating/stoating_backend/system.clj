(ns stoating.stoating-backend.system
  "The running app as an Integrant system (https://github.com/weavejester/integrant): the database, then the HTTP
   server using it. `config` reads the profile's values; `start`/`stop` run it. The REPL's dev.system and the
   jar's main both go through here."
  (:require [clojure.java.io :as io]
            [integrant.core :as ig]
            [stoating.config.interface :as config]
            [stoating.db.interface :as db]
            [stoating.http.interface :as http]
            [stoating.stoating-backend.api :as api]
            [stoating.stoating-backend.schema :as schema]))

(defmethod ig/init-key :stoating/db
  [_ db-config]
  (let [conn (db/connect db-config)]
    (db/ensure-schema! conn schema/schema)
    conn))

(defmethod ig/init-key :stoating/http
  [_ {:keys [conn live-css?] :as http-config}]
  (-> (api/routes {:conn conn :live-css? live-css?})
      (http/handler {:static-root "public" :spa-index "public/index.html"})
      (http/start-server http-config)))

(defmethod ig/halt-key! :stoating/http
  [_ server]
  (http/stop-server server))

(defn config
  "The Integrant config for `profile` (:dev, :test or :prod)."
  [profile]
  (let [{:keys [db http]} (config/read-config (io/resource "stoating/config.edn") {:profile profile})]
    {:stoating/db db
     :stoating/http (assoc http :conn (ig/ref :stoating/db))}))

(defn start
  "The running system for `profile`."
  [profile]
  (ig/init (config profile)))

(defn stop
  [system]
  (ig/halt! system))

(defn port
  "The port the system's HTTP server listens on (the one Jetty picked, for port 0)."
  [system]
  (-> system :stoating/http .getURI .getPort))
