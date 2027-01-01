(ns stoating.stoating-backend.stylesheet
  "stoating's stylesheet: its theme over stoating.styles' defaults, and its own rules. The backend serves it as
   /app.css. In dev, saving this file (or re-evaluating it in the REPL) swaps the new CSS into the open page: see
   dev.css."
  (:require [stoating.styles.interface :as styles]))

(def theme
  "stoating's colours, over stoating.styles' defaults."
  {:color/accent "#0f766e"})

(def dark-theme
  {:color/background "#0c0a09"
   :color/surface "#1c1917"
   :color/text "#f5f5f4"
   :color/muted "#a8a29e"
   :color/border "#292524"
   :color/accent "#2dd4bf"
   :color/accent-text "#042f2e"})

(def rules
  "stoating's own rules (Garden data), after the base ones."
  [])

(defn css
  "The CSS text."
  []
  (styles/css {:theme theme :dark-theme dark-theme :rules rules}))
