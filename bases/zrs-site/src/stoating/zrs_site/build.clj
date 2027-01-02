(ns stoating.zrs-site.build
  "Writes zacharyrslade.com as static files: each language's page, the stylesheet, and the images and icons
   (resources/zrs_site/public). nginx serves the folder; there is no process behind it. The stoats' script
   (stoating.zrs-frontend) is compiled by shadow-cljs into js/ beside them (clojure -T:build site-zrs does both).

   clojure -M:dev -m stoating.zrs-site.build target/zacharyrslade"
  (:require [clojure.java.io :as io]
            [replicant.string :as rs]
            [stoating.styles.interface :as styles]
            [stoating.zrs-site.content :as content]
            [stoating.zrs-site.stylesheet :as stylesheet]
            [stoating.zrs-site.views :as views]))

(def theme
  "zacharyrslade.com's colours, over stoating.styles' defaults (Portfolio's zacharyrslade background uses it too)."
  stylesheet/theme)

(defn page-html
  "The page for `lang` as HTML text (the dev server renders it per request)."
  [lang]
  (str "<!doctype html>" (rs/render (views/document lang (views/home lang)))))

(defn css
  "The stylesheet's text."
  []
  (styles/css {:theme theme :rules stylesheet/rules}))

(def public
  "The folder of files served as they are, on the classpath."
  "zrs_site/public")

(defn- page-file
  [out-dir {:keys [path]}]
  (io/file out-dir (subs path 1) "index.html"))

(defn- write!
  [file text]
  (io/make-parents file)
  (spit file text)
  (str file))

(defn- copy-public!
  "Copies the public folder's files into `out-dir`; the files written."
  [out-dir]
  (let [root (io/file (io/resource public))]
    (for [file (file-seq root)
          :when (.isFile file)
          :let [relative (str (.relativize (.toPath root) (.toPath file)))
                target (io/file out-dir relative)]]
      (do (io/make-parents target)
          (io/copy file target)
          (str target)))))

(defn build!
  "Writes the site into `out-dir`; the files written."
  [out-dir]
  (-> (mapv (fn [{:keys [lang] :as language}]
              (write! (page-file out-dir language) (page-html lang)))
            content/languages)
      (conj (write! (io/file out-dir "app.css") (css)))
      (into (copy-public! out-dir))))

(defn -main
  [& [out-dir]]
  (doseq [file (build! (or out-dir "target/zacharyrslade"))]
    (println "wrote" file)))
