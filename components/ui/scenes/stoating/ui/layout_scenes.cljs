(ns stoating.ui.layout-scenes
  (:require [portfolio.replicant :refer-macros [defscene]]
            [stoating.ui.interface :as ui]))

(defscene card
  (ui/card {:title "Counter"}
           [:p "A titled box around its content."]))

(defscene card-without-title
  (ui/card {}
           [:p "No title: the content alone."]))

(defscene stack
  (ui/stack (ui/card {:title "One"} [:p "First"])
            (ui/card {:title "Two"} [:p "Second"])
            (ui/card {:title "Three"} [:p "Third"])))

(defscene page
  (ui/page {:title "Demos"
            :nav [{:href "#" :label "Demos" :current? true}
                  {:href "#" :label "About"}]}
           (ui/stack (ui/card {:title "Counter"}
                              [:p "Clicked " [:strong 3] " times."]
                              (ui/button {:label "+1" :actions [[:counter/inc]]}))
                     (ui/card {:title "Notes"}
                              [:p "The page's header, its navigation (the current page marked), then its content."]))))

(defscene page-without-nav
  (ui/page {:title "A page"}
           [:p "Just a title and the content."]))
