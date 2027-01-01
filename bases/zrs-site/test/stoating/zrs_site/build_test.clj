(ns stoating.zrs-site.build-test
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [stoating.zrs-site.build :as build]))

(defn- temp-dir
  []
  (str (java.nio.file.Files/createTempDirectory "zrs-site" (make-array java.nio.file.attribute.FileAttribute 0))))

(deftest writes-each-language-and-the-stylesheet
  (let [out (temp-dir)
        written (build/build! out)]
    (is (= 3 (count written)))
    (testing "English at the top, German under /de/"
      (let [en (slurp (io/file out "index.html"))
            de (slurp (io/file out "de" "index.html"))]
        (is (str/starts-with? en "<!doctype html>"))
        (is (str/includes? en "<html lang=\"en\">"))
        (is (str/includes? en "Software engineer."))
        (is (str/includes? de "<html lang=\"de\">"))
        (is (str/includes? de "Softwareentwickler."))))
    (testing "the stylesheet, from the site's theme"
      (is (str/includes? (slurp (io/file out "app.css")) "--color-accent:#9333ea")))))
