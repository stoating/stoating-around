(ns stoating.styles.interface-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [stoating.styles.interface :as styles]))

(deftest a-theme-becomes-css-variables
  (let [css (styles/css {:theme {:color/accent "#2563eb"}})]
    (testing "the app's value over the default, the defaults for the rest"
      (is (str/includes? css "--color-accent:#2563eb"))
      (is (str/includes? css "--font-body:")))
    (testing "the base rules use the variables"
      (is (str/includes? css ".button-primary{background:var(--color-accent)")))))

(deftest dark-mode-and-app-rules
  (let [css (styles/css {:dark-theme {:color/background "#0c0a09"}
                         :rules [[:.hero {:font-size "3rem"}]]})]
    (is (str/includes? css "@media(prefers-color-scheme:dark){:root{--color-background:#0c0a09}}"))
    (is (str/includes? css "--color-background:#0c0a09"))
    (is (str/includes? css ".hero{font-size:3rem}"))))

(deftest a-theme-under-a-selector
  (is (= ".theme-x{--color-accent:#2563eb}" (styles/theme-css ".theme-x" {:color/accent "#2563eb"}))))
