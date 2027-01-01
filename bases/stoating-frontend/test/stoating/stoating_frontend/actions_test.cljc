(ns stoating.stoating-frontend.actions-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [replicant.string :as rs]
            [stoating.dispatch.interface :as dispatch]
            [stoating.stoating-frontend.actions :as actions]
            [stoating.stoating-frontend.views :as views]))

(deftest the-counter
  (let [store (atom {:counter 0})
        nexus (dispatch/nexus {:actions actions/actions})]
    (dispatch/dispatch! nexus store [[:counter/inc] [:counter/inc] [:counter/inc]])
    (is (= 3 (:counter @store)))
    (dispatch/dispatch! nexus store [[:counter/reset]])
    (is (= 0 (:counter @store)))))

(deftest the-ping-answer
  (testing "loaded: the backend's visits"
    (is (= [[:store/assoc-in [:ping] {:status :loaded :data {:visits 3}}]]
           (actions/ping-loaded {} {:visits 3} nil))))
  (testing "failed: the error"
    (is (= :failed (-> (actions/ping-loaded {} nil "GET /api/ping -> 502") first last :status)))))

(deftest the-page-renders
  (let [html (rs/render (views/app {:counter 2 :ping {:status :loaded :data {:visits 5}}}))]
    (is (str/includes? html "<strong>2</strong>"))
    (is (str/includes? html "pinged 5 times"))))
