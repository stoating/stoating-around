(ns stoating.ui.interface-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [replicant.string :as rs]
            [stoating.ui.interface :as ui]))

(deftest renders-to-html
  (let [html (rs/render (ui/page {:title "Demos" :nav [{:href "/" :label "Home" :current? true}]}
                                 (ui/card {:title "Counter"} [:p "Clicked 3 times"])))]
    (testing "the page, its nav and its content"
      (is (str/includes? html "<h1 class=\"page-title\">Demos</h1>"))
      (is (str/includes? html "aria-current=\"page\""))
      (is (str/includes? html "Clicked 3 times")))))

(deftest buttons-carry-actions-as-data
  (let [[tag attrs label] (ui/button {:label "+1" :actions [[:counter/inc]]})]
    (is (= :button tag))
    (is (= {:click [[:counter/inc]]} (:on attrs)))
    (is (= ["button" "button-primary"] (:class attrs)))
    (is (= "+1" label)))
  (testing "without actions: no :on; disabled"
    (let [[_ attrs] (ui/button {:label "x" :disabled? true :variant :quiet})]
      (is (nil? (:on attrs)))
      (is (:disabled attrs))
      (is (= ["button" "button-quiet"] (:class attrs))))))

(deftest external-links-are-safe
  (let [[_ attrs] (ui/link {:href "https://example.org" :label "x" :external? true})]
    (is (= "noopener noreferrer" (:rel attrs)))))
