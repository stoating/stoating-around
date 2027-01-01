(ns stoating.config.interface-test
  (:require [clojure.java.io :as io]
            [clojure.test :refer [deftest is testing]]
            [stoating.config.interface :as config]
            [stoating.secret.interface :as secret]))

(def ^:private source
  (io/resource "stoating-config-test.edn"))

(deftest reads-a-profile
  (testing "#profile picks the profile's value"
    (is (= 3010 (:port (config/read-config source {:profile :dev}))))
    (is (= 8080 (:port (config/read-config source {:profile :prod}))))))

(deftest secret-values-stay-hidden
  (let [{:keys [token] :as cfg} (config/read-config source {:profile :dev})]
    (is (secret/secret? token))
    (is (= "dev-token" (secret/reveal token)))
    (is (not (re-find #"dev-token" (pr-str cfg))) "printing the config shows no secret")))
