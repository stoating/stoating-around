(ns stoating.dispatch.interface-test
  (:require [clojure.test :refer [deftest is testing]]
            [stoating.dispatch.interface :as dispatch]))

(def ^:private actions
  {:counter/inc (fn [state] [[:store/assoc-in [:counter] (inc (:counter state 0))]])
   :counter/reset (fn [_] [[:store/dissoc [:counter]]])
   :form/clear (fn [_] [[:store/dissoc [:form :name]]])
   :name/typed (fn [_ value] [[:store/assoc-in [:name] value]])})

(deftest actions-change-the-store
  (let [store (atom {})
        nexus (dispatch/nexus {:actions actions})]
    (testing "an action expands to effects, which change the store"
      (dispatch/dispatch! nexus store [[:counter/inc] [:counter/inc]])
      (is (= 2 (:counter @store))))
    (testing "dissoc"
      (dispatch/dispatch! nexus store [[:counter/reset]])
      (is (not (contains? @store :counter))))
    (testing "dissoc, deeper: only that key"
      (reset! store {:form {:name "x" :email "y"}})
      (dispatch/dispatch! nexus store [[:form/clear]])
      (is (= {:form {:email "y"}} @store)))
    (testing "a placeholder reads the dispatch data (in the browser: the DOM event)"
      (dispatch/dispatch! nexus store {:replicant/dom-event #?(:cljs #js {:target #js {:value "Ada"}}
                                                               :clj {:target {:value "Ada"}})}
                          [[:name/typed [:event.target/value]]])
      (is (= "Ada" (:name @store))))))

(deftest an-app-adds-effects
  (let [store (atom {})
        seen (atom [])
        nexus (dispatch/nexus {:actions {:greet (fn [_ who] [[:test/record who]])}
                               :effects {:test/record (fn [_ctx _store who] (swap! seen conj who))}})]
    (dispatch/dispatch! nexus store [[:greet "world"]])
    (is (= ["world"] @seen))))
