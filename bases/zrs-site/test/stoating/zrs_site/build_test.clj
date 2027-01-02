(ns stoating.zrs-site.build-test
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [stoating.zrs-site.build :as build]))

(defn- temp-dir
  []
  (str (java.nio.file.Files/createTempDirectory "zrs-site" (make-array java.nio.file.attribute.FileAttribute 0))))

(deftest writes-each-language-the-stylesheet-and-the-files
  (let [out (temp-dir)
        written (set (map #(str (.relativize (.toPath (io/file out)) (.toPath (io/file %)))) (build/build! out)))]
    (testing "the pages, the stylesheet, the images and icons"
      (is (every? written ["index.html" "de/index.html" "app.css" "favicon.ico" "site.webmanifest"
                           "images/sunset.webp" "images/stoating-stoat.png"])))
    (testing "English at the top, German under /de/, each linking the other"
      (let [en (slurp (io/file out "index.html"))
            de (slurp (io/file out "de" "index.html"))]
        (is (str/starts-with? en "<!doctype html>"))
        (is (str/includes? en "<html lang=\"en\">"))
        (is (str/includes? en "Lifelong learner"))
        (is (str/includes? en "href=\"/de/\""))
        (is (str/includes? de "<html lang=\"de\">"))
        (is (str/includes? de "Lebenslang lernend"))
        (is (str/includes? de "href=\"/\""))))
    (testing "the stylesheet: the site's theme and rules"
      (let [css (slurp (io/file out "app.css"))]
        (is (str/includes? css "--color-accent:#0ea5e9"))
        (is (str/includes? css ".zrs-hero"))))))
