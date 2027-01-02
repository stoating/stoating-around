(ns stoating.zrs-site.views-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [replicant.string :as rs]
            [stoating.zrs-site.content :as content]
            [stoating.zrs-site.views :as views]))

(deftest content-is-one-language-at-a-time
  (is (= "Stuttgart, Deutschland" (get-in (content/page :de) [:about :items 2 :value])))
  (is (= "B1" (get-in (content/page :de) [:resume :languages :items 1 :level])) "untranslated text stays")
  (is (not (str/includes? (get-in (content/page :en) [:about :description]) "\n")) "wrapped text, one line"))

(deftest the-page-has-every-section-and-its-links
  (let [html (rs/render (views/home :en))]
    (testing "each section, as the navigation names them"
      (doseq [id ["hero" "about" "resume" "stoating" "contact"]]
        (is (str/includes? html (str "id=\"" id "\"")))
        (is (str/includes? html (str "href=\"#" id "\"")))))
    (testing "email, profiles (opening safely) and the printed résumés"
      (is (str/includes? html "href=\"mailto:zack.slade@gmail.com\""))
      (is (str/includes? html "href=\"https://github.com/stoating\" target=\"_blank\" rel=\"noopener noreferrer\""))
      (is (str/includes? html "href=\"/resume-de.pdf\"")))
    (testing "the critters, for the script"
      (is (str/includes? html "data-id=\"stoat-top-hat\"")))
    (testing "every skill as a meter"
      (is (= 12 (count (re-seq #"role=\"meter\"" html)))))))
