(ns stoating.styles.interface
  "An app's CSS, from data (Garden: https://github.com/noprompt/garden): a theme (colours, fonts, spacing) becomes
   CSS variables, with the base rules for stoating.ui's classes and dark mode; an app adds its own rules.

   (styles/css {:theme {:color/accent \"#2563eb\"} :rules [[:.hero {:font-size \"3rem\"}]]})"
  (:require [stoating.styles.core :as core]))

(def default-theme
  "The theme's keys and their defaults; an app overrides what it wants."
  core/default-theme)

(defn css
  "The CSS text: `opts`' :theme (over default-theme), the base rules, then `opts`' :rules (Garden data).
   :dark-theme, when given, applies under prefers-color-scheme: dark."
  [opts]
  (core/css opts))

(defn theme-css
  "The CSS text setting `theme`'s variables (only those given) under `selector`: a theme switched by a class, e.g.
   (theme-css \".theme-dark\" {:color/background \"#000\"})."
  [selector theme]
  (core/theme-css selector theme))
