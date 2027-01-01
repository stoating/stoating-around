(ns stoating.db.core
  (:require [datomic.client.api :as d]))

(defn- absolute-storage-dir
  "Datomic Local takes only an absolute folder (or :mem): a relative one is taken from the working directory. Canonical,
   so one folder always has one name: Datomic Local keeps a client per folder, and a second one would find it locked."
  [storage-dir]
  (if (keyword? storage-dir)
    storage-dir
    (.getCanonicalPath (java.io.File. (str storage-dir)))))

(defn- client
  [{:keys [system storage-dir]}]
  (d/client {:server-type :datomic-local
             :system system
             :storage-dir (absolute-storage-dir storage-dir)}))

(defn connect
  [{:keys [db-name] :as config}]
  (let [c (client config)]
    (d/create-database c {:db-name db-name})
    (d/connect c {:db-name db-name})))

(defn temp-conn
  []
  (connect {:system "temp" :storage-dir :mem :db-name (str "temp-" (random-uuid))}))

(defn ensure-schema!
  [conn schema]
  (when (seq schema)
    (d/transact conn {:tx-data schema})))

(defn transact!
  [conn tx-data]
  (d/transact conn {:tx-data tx-data}))

(defn db
  [conn]
  (d/db conn))

(defn q
  [query & inputs]
  (apply d/q query inputs))

(defn pull
  [db pattern eid]
  (d/pull db pattern eid))

(defn as-of
  [db t]
  (d/as-of db t))

(defn delete-database!
  [{:keys [db-name] :as config}]
  (d/delete-database (client config) {:db-name db-name}))
