(ns stoating.db.interface-test
  (:require [clojure.test :refer [deftest is testing]]
            [stoating.db.interface :as db]))

(def ^:private schema
  [{:db/ident :greeting/text
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one
    :db/unique :db.unique/identity}
   {:db/ident :greeting/count
    :db/valueType :db.type/long
    :db/cardinality :db.cardinality/one}])

(deftest a-temp-database-round-trip
  (let [conn (db/temp-conn)]
    (db/ensure-schema! conn schema)
    (testing "ensuring the schema again is a no-op"
      (db/ensure-schema! conn schema))
    (let [{:keys [db-after]} (db/transact! conn [{:greeting/text "hello" :greeting/count 1}])]
      (is (= #{["hello"]} (set (db/q '[:find ?t :where [_ :greeting/text ?t]] db-after))))
      (is (= {:greeting/text "hello" :greeting/count 1}
             (db/pull db-after [:greeting/text :greeting/count] [:greeting/text "hello"]))))
    (testing "history: the database as it was before a change"
      (let [before (db/db conn)]
        (db/transact! conn [{:greeting/text "hello" :greeting/count 2}])
        (is (= 1 (:greeting/count (db/pull before [:greeting/count] [:greeting/text "hello"]))))
        (is (= 2 (:greeting/count (db/pull (db/db conn) [:greeting/count] [:greeting/text "hello"]))))))))

(deftest temp-databases-are-separate
  (let [a (db/temp-conn)
        b (db/temp-conn)]
    (db/ensure-schema! a schema)
    (db/transact! a [{:greeting/text "only in a"}])
    (db/ensure-schema! b schema)
    (is (empty? (db/q '[:find ?t :where [_ :greeting/text ?t]] (db/db b))))))

(deftest a-folder-on-disk-relative-or-absolute
  (let [dir (str (java.nio.file.Files/createTempDirectory "stoating-db" (make-array java.nio.file.attribute.FileAttribute 0)))
        config {:system "test" :storage-dir dir :db-name "on-disk"}]
    (testing "an absolute folder: the database lives there, and survives a new connection"
      (let [conn (db/connect config)]
        (db/ensure-schema! conn schema)
        (db/transact! conn [{:greeting/text "kept"}]))
      (is (= #{["kept"]} (set (db/q '[:find ?t :where [_ :greeting/text ?t]] (db/db (db/connect config)))))))
    (testing "a relative folder is taken from the working directory, as Datomic Local needs an absolute one"
      (let [relative (str (.relativize (.toPath (java.io.File. (System/getProperty "user.dir")))
                                       (.toPath (java.io.File. dir))))]
        (is (= #{["kept"]} (set (db/q '[:find ?t :where [_ :greeting/text ?t]]
                                      (db/db (db/connect (assoc config :storage-dir relative)))))))))
    (db/delete-database! config)))
