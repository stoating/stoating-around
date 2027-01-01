(ns stoating.secret.interface-test
  (:require [clojure.test :refer [deftest is testing]]
            [stoating.secret.interface :as secret]))

(deftest a-secret-never-shows-itself
  (let [token (secret/wrap "abc123")]
    (testing "printed, as a string, or inside data: redacted"
      (is (= "<redacted>" (str token)))
      (is (= "<redacted>" (pr-str token)))
      (is (= "{:token <redacted>}" (pr-str {:token token}))))
    (testing "revealed: the value"
      (is (= "abc123" (secret/reveal token))))
    (testing "wrapping a secret again changes nothing; revealing a plain value gives it back"
      (is (identical? token (secret/wrap token)))
      (is (= "plain" (secret/reveal "plain"))))
    (is (secret/secret? token))
    (is (not (secret/secret? "abc123")))))
