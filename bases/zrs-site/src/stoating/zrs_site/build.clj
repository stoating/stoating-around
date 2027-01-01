(ns stoating.zrs-site.build
  "Writes zacharyrslade.com as static files: each language's page and the stylesheet. nginx serves the folder; there
   is no process behind it.

   clojure -M:dev -m stoating.zrs-site.build target/zacharyrslade"
  (:require [clojure.java.io :as io]
            [replicant.string :as rs]
            [stoating.styles.interface :as styles]
            [stoating.zrs-site.content :as content]
            [stoating.zrs-site.views :as views]))

(def theme
  "zacharyrslade.com's colours, over stoating.styles' defaults."
  {:color/accent "#9333ea"})

(defn page-html
  "The page for `lang` as HTML text (the dev server renders it per request)."
  [lang]
  (str "<!doctype html>"
       (rs/render (views/document lang (:title (content/text lang)) (views/home lang)))))

(defn css
  "The stylesheet's text."
  []
  (styles/css {:theme theme}))

(defn- page-file
  [out-dir {:keys [path]}]
  (io/file out-dir (subs path 1) "index.html"))

(defn- write!
  [file text]
  (io/make-parents file)
  (spit file text)
  (str file))

(defn build!
  "Writes the site into `out-dir`; the files written."
  [out-dir]
  (conj (mapv (fn [{:keys [lang] :as language}]
                (write! (page-file out-dir language) (page-html lang)))
              content/languages)
        (write! (io/file out-dir "app.css") (css))))

(defn -main
  [& [out-dir]]
  (doseq [file (build! (or out-dir "target/zacharyrslade"))]
    (println "wrote" file)))
