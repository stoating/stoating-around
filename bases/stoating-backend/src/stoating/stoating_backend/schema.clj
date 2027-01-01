(ns stoating.stoating-backend.schema
  "stoating's Datomic schema: attribute maps, transacted at every start (an unchanged attribute is a no-op). Add an
   attribute here; never change or remove one in place (Datomic keeps history: grow the schema, don't break it).")

(def schema
  [{:db/ident :counter/id
    :db/valueType :db.type/keyword
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity
    :db/doc "A named counter, e.g. :visits."}
   {:db/ident :counter/value
    :db/valueType :db.type/long
    :db/cardinality :db.cardinality/one}])
