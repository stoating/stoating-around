(ns stoating.zrs-site.views-scenes
  "zacharyrslade.com's sections, one scene each, in English and German, and the whole page. Pick the zacharyrslade
   background (Portfolio's background menu) for the site's theme. The stoats don't run here: their script starts on
   the real page (bb zrs: http://localhost:3020)."
  (:require [portfolio.replicant :refer-macros [defscene]]
            [stoating.zrs-site.content :as content]
            [stoating.zrs-site.views :as views]))

(def ^:private en (content/page :en))
(def ^:private de (content/page :de))

(defn- framed
  "Sections in the page's frame (its root class, so its rules apply), with a screen 44rem tall: a scene's frame has
   no screen of its own to measure."
  [& sections]
  (into [:div.zrs {:style {:--zrs-screen "44rem"}}] sections))

(defn- over-a-backdrop
  [page]
  (framed (views/navbar page) [:div {:style {:height "6rem" :background "#64748b"}}]))

(defscene navigation-en
  (over-a-backdrop en))

(defscene navigation-de
  (over-a-backdrop de))

(defscene hero-en
  (framed (views/hero en)))

(defscene hero-de
  (framed (views/hero de)))

(defscene about-en
  (framed (views/about en)))

(defscene about-de
  (framed (views/about de)))

(defscene resume-en
  (framed (views/resume en)))

(defscene resume-de
  (framed (views/resume de)))

(defscene stoating
  (framed (views/stoating en)))

(defscene contact-en
  (framed (views/contact en)))

(defscene contact-de
  (framed (views/contact de)))

(defscene footer
  (framed (views/footer en)))

(defscene whole-page-en
  (framed (views/home :en)))

(defscene whole-page-de
  (framed (views/home :de)))
