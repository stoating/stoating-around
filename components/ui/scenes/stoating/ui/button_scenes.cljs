(ns stoating.ui.button-scenes
  (:require [portfolio.replicant :refer-macros [defscene]]
            [stoating.ui.interface :as ui]))

(defscene primary
  (ui/button {:label "Save" :actions [[:demo/save]]}))

(defscene quiet
  (ui/button {:label "Cancel" :variant :quiet :actions [[:demo/cancel]]}))

(defscene disabled
  [:div {:style {:display "flex" :gap "1rem"}}
   (ui/button {:label "Primary" :disabled? true})
   (ui/button {:label "Quiet" :variant :quiet :disabled? true})])

(defscene long-label
  (ui/button {:label "A button whose label goes on for rather longer than it should"}))
