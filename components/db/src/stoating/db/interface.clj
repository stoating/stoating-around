(ns stoating.db.interface
  "Datomic Local (https://docs.datomic.com/datomic-local.html): the database in-process, on disk or in memory, no
   transactor and no port. Generic: an app brings its schema as data (attribute maps), and owns its queries.

   (def conn (db/connect {:system \"stoating\" :storage-dir \"/var/lib/stoating/data/datomic\" :db-name \"stoating\"}))
   (db/ensure-schema! conn [{:db/ident :greeting/text :db/valueType :db.type/string
                             :db/cardinality :db.cardinality/one}])
   (db/transact! conn [{:greeting/text \"hello\"}])
   (db/q '[:find ?t :where [_ :greeting/text ?t]] (db/db conn))

   :storage-dir :mem keeps it in memory: what tests use (`temp-conn`)."
  (:require [stoating.db.core :as core]))

(defn connect
  "A connection to `config`'s database, created when it isn't there yet. `config`: :system (a name grouping
   databases), :storage-dir (a folder, absolute or relative to the working directory; or :mem), :db-name."
  [config]
  (core/connect config))

(defn temp-conn
  "A connection to a new, empty in-memory database of its own: for tests and the REPL."
  []
  (core/temp-conn))

(defn ensure-schema!
  "Transacts `schema` (attribute maps) into `conn`. Safe to run at every start: an unchanged attribute is a no-op."
  [conn schema]
  (core/ensure-schema! conn schema))

(defn transact!
  "Transacts `tx-data` into `conn`; the transaction's result (:db-before, :db-after, :tx-data, :tempids)."
  [conn tx-data]
  (core/transact! conn tx-data))

(defn db
  "The database's current value."
  [conn]
  (core/db conn))

(defn q
  "Runs a Datalog `query` over `inputs` (a database value first)."
  [query & inputs]
  (apply core/q query inputs))

(defn pull
  "The entity `eid` in `db`, shaped by `pattern`."
  [db pattern eid]
  (core/pull db pattern eid))

(defn as-of
  "The database as it was at `t` (a t, a transaction id or a date): Datomic keeps history."
  [db t]
  (core/as-of db t))

(defn delete-database!
  "Deletes `config`'s database, for good: what a nightly reset of demo data does before connecting again."
  [config]
  (core/delete-database! config))
