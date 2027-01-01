(ns stoating.zrs-site.views
  "zacharyrslade.com's pages as hiccup, from stoating.ui's building blocks: rendered to HTML at build time, no
   JavaScript needed to read them."
  (:require [stoating.ui.interface :as ui]
            [stoating.zrs-site.content :as content]))

(defn- language-nav
  [current]
  (for [{:keys [lang path label]} content/languages]
    {:href path :label label :current? (= lang current)}))

(defn home
  [lang]
  (let [{:keys [title tagline about]} (content/text lang)]
    (ui/page {:title title :nav (language-nav lang)}
             (ui/card {}
                      [:p [:strong tagline]]
                      [:p about]))))

(defn document
  "A whole HTML document around `body` (hiccup), for `lang`."
  [lang title body]
  [:html {:lang (name lang)}
   [:head
    [:meta {:charset "utf-8"}]
    [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
    [:title title]
    [:link {:rel "stylesheet" :href "/app.css"}]]
   [:body body]])
