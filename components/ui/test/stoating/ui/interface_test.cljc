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

(deftest icons-are-svg-in-the-text-colour
  (let [drawing {:view-box "0 0 24 24" :children [[:path {:d "M0 0h24v24z"}]]}
        [tag attrs path] (ui/icon {:icon drawing})]
    (is (= [:svg "0 0 24 24" "currentColor" "true"] [tag (:viewBox attrs) (:fill attrs) (:aria-hidden attrs)]))
    (is (= [:path {:d "M0 0h24v24z"}] path))
    (testing "a label makes it an image screen readers name"
      (let [[_ attrs] (ui/icon {:icon drawing :label "Star" :class "big"})]
        (is (= ["img" "Star" nil] ((juxt :role :aria-label :aria-hidden) attrs)))
        (is (= ["icon" "big"] (:class attrs)))))
    (testing "more classes: a collection, or a string the browser would refuse, split"
      (is (= ["icon" "a" "b"] (:class (second (ui/icon {:icon drawing :class ["a" "b"]})))))
      (is (= ["icon" "a" "b"] (:class (second (ui/icon {:icon drawing :class "a  b"}))))))))

(deftest shapes-morph-through-their-paths-and-back
  (let [html (rs/render (ui/morphing-svg {:view-box "0 0 10 10"
                                          :layers [{:paths ["M0 0" "M1 1"] :fill "#000" :duration-ms 5000}
                                                   {:paths ["M2 2"] :fill "#fff" :transform "translate(1 1)"}]}))]
    (is (str/includes? html "values=\"M0 0;M1 1;M0 0\""))
    (is (str/includes? html "dur=\"5000ms\""))
    (is (str/includes? html "<g transform=\"translate(1 1)\"><path d=\"M2 2\" fill=\"#fff\"></path></g>"))))

(deftest meters-fill-to-their-value
  (let [[_ attrs [_ fill]] (ui/meter {:value 3 :max 5 :label "3 of 5"})]
    (is (= 3 (:aria-valuenow attrs)))
    (is (= "60%" (get-in fill [:style :width])))))
