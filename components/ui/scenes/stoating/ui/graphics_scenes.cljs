(ns stoating.ui.graphics-scenes
  (:require [portfolio.replicant :refer-macros [defscene]]
            [stoating.ui.interface :as ui]))

(def ^:private star
  {:view-box "0 0 24 24"
   :children [[:path {:d "M12 2l3 7h7l-5.5 4.5 2 7.5-6.5-4.5-6.5 4.5 2-7.5-5.5-4.5h7z"}]]})

(defscene icon-in-text
  [:p "Inline, as tall as the text and in its colour: " (ui/icon {:icon star}) " (decorative), "
   (ui/icon {:icon star :label "Favourite"}) " (labelled)."])

(defscene icon-sizes
  [:div {:style {:display "flex" :gap "1rem" :align-items "center" :color "#9333ea"}}
   [:span {:style {:font-size "1rem"}} (ui/icon {:icon star})]
   [:span {:style {:font-size "2rem"}} (ui/icon {:icon star})]
   [:span {:style {:font-size "3rem"}} (ui/icon {:icon star})]])

(def ^:private wave-a "M0 60 C150 20 300 100 450 60 C600 20 750 100 900 60 L900 150 L0 150 Z")
(def ^:private wave-b "M0 80 C150 120 300 40 450 80 C600 120 750 40 900 80 L900 150 L0 150 Z")
(def ^:private wave-c "M0 100 C150 70 300 130 450 100 C600 70 750 130 900 100 L900 150 L0 150 Z")
(def ^:private wave-d "M0 110 C150 140 300 80 450 110 C600 140 750 80 900 110 L900 150 L0 150 Z")

(defscene morphing-waves
  [:div {:style {:background "#0f172a"}}
   (ui/morphing-svg {:view-box "0 0 900 150"
                     :layers [{:paths [wave-a wave-b] :fill "#334155" :duration-ms 6000}
                              {:paths [wave-c wave-d] :fill "#ffffff" :duration-ms 4000}]})])

(defscene still-shape
  (ui/morphing-svg {:view-box "0 0 900 150" :layers [{:paths [wave-a] :fill "#9333ea"}]}))

(defscene meters
  [:div {:style {:display "grid" :gap "0.5rem" :max-width "20rem"}}
   (ui/meter {:value 1 :max 5 :label "Level 1 of 5"})
   (ui/meter {:value 3 :max 5 :label "Level 3 of 5"})
   (ui/meter {:value 5 :max 5 :label "Level 5 of 5"})])
