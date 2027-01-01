(ns stoating.stoating-backend.system-test
  (:require [cheshire.core :as cheshire]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [stoating.stoating-backend.system :as system]))

(defn- get-text
  [port path]
  (slurp (str "http://127.0.0.1:" port path)))

(deftest the-whole-system-over-http
  (let [running (system/start :test)
        port (system/port running)]
    (try
      (testing "healthz: ok, with the database's basis"
        (is (true? (get (cheshire/parse-string (get-text port "/healthz")) "ok"))))
      (testing "ping counts visits in Datomic"
        (is (= 1 (get (cheshire/parse-string (get-text port "/api/ping")) "visits")))
        (is (= 2 (get (cheshire/parse-string (get-text port "/api/ping")) "visits"))))
      (testing "the stylesheet, from the theme"
        (is (str/includes? (get-text port "/app.css") "--color-accent:#0f766e")))
      (finally
        (system/stop running)))))
