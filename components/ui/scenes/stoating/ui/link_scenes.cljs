(ns stoating.ui.link-scenes
  (:require [portfolio.replicant :refer-macros [defscene]]
            [stoating.ui.interface :as ui]))

(defscene internal
  [:p "Read the " (ui/link {:href "#about" :label "about page"}) " first."])

(defscene external
  [:p "Built with " (ui/link {:href "https://replicant.fun" :label "Replicant" :external? true}) "."])
