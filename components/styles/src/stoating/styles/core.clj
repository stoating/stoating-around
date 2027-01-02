(ns stoating.styles.core)

;; Garden 1.3.10's garden.color defines abs, which Clojure 1.11 added to clojure.core: loading it prints "abs already
;; refers to". Load it first with that warning (and only it) silenced.
(binding [*err* (java.io.StringWriter.)]
  (require 'garden.color))

(require '[garden.core :as garden]
         '[garden.stylesheet :as stylesheet])

(def default-theme
  {:color/background "#fafaf9"
   :color/surface "#ffffff"
   :color/text "#1c1917"
   :color/muted "#78716c"
   :color/accent "#0f766e"
   :color/accent-text "#ffffff"
   :color/border "#e7e5e4"
   :font/body "system-ui, -apple-system, 'Segoe UI', sans-serif"
   :font/mono "ui-monospace, 'SF Mono', Menlo, monospace"
   :space/unit "0.5rem"
   :radius/base "0.5rem"
   :width/content "60rem"})

(defn- variable-name
  [k]
  (str "--" (namespace k) "-" (name k)))

(defn- variables
  [theme]
  (into {} (map (fn [[k v]] [(variable-name k) v])) theme))

(defn- var-ref
  [k]
  (str "var(" (variable-name k) ")"))

(def base-rules
  [[:*, :*:before, :*:after {:box-sizing "border-box"}]
   [:body {:margin 0
           :font-family (var-ref :font/body)
           :background (var-ref :color/background)
           :color (var-ref :color/text)
           :line-height 1.5}]
   [:code :pre {:font-family (var-ref :font/mono)}]
   [:.page {:max-width (var-ref :width/content)
            :margin "0 auto"
            :padding (str "calc(" (var-ref :space/unit) " * 4)")}]
   [:.page-header {:display "flex" :align-items "baseline" :justify-content "space-between" :gap "1rem"
                   :flex-wrap "wrap"}]
   [:.page-title {:margin 0}]
   [:.nav {:display "flex" :gap "1rem" :list-style "none" :margin 0 :padding 0}]
   [:.nav-link {:color (var-ref :color/muted) :text-decoration "none"}
    [:&:hover {:color (var-ref :color/text)}]
    [(keyword "&[aria-current=page]") {:color (var-ref :color/accent) :font-weight 600}]]
   [:.page-main {:margin-top (str "calc(" (var-ref :space/unit) " * 4)")}]
   [:.stack {:display "flex" :flex-direction "column" :gap (str "calc(" (var-ref :space/unit) " * 2)")}]
   [:.card {:background (var-ref :color/surface)
            :border (str "1px solid " (var-ref :color/border))
            :border-radius (var-ref :radius/base)
            :padding (str "calc(" (var-ref :space/unit) " * 3)")}]
   [:.card-title {:margin-top 0 :font-size "1.125rem"}]
   [:.button {:font "inherit" :cursor "pointer" :border-radius (var-ref :radius/base)
              :padding (str (var-ref :space/unit) " calc(" (var-ref :space/unit) " * 2)")
              :border (str "1px solid " (var-ref :color/accent))}
    [:&:disabled {:opacity 0.5 :cursor "not-allowed"}]]
   [:.button-primary {:background (var-ref :color/accent) :color (var-ref :color/accent-text)}]
   [:.button-quiet {:background "transparent" :color (var-ref :color/accent)}]
   [:.link {:color (var-ref :color/accent)}]
   [:.icon {:width "1em" :height "1em" :vertical-align "-0.125em" :flex-shrink 0}]
   [:.morphing-svg {:display "block" :width "100%" :height "auto"}]
   [:.meter {:height "0.75rem" :border-radius "9999px" :background (var-ref :color/border) :overflow "hidden"}]
   [:.meter-fill {:height "100%" :border-radius "9999px" :background (var-ref :color/accent)}]])

(defn css
  [{:keys [theme dark-theme rules]}]
  (garden/css
   {:pretty-print? false}
   (concat
    [[":root" (variables (merge default-theme theme))]]
    (when dark-theme
      [(stylesheet/at-media {:prefers-color-scheme "dark"}
                            [":root" (variables dark-theme)])])
    base-rules
    rules)))

(defn theme-css
  [selector theme]
  (garden/css {:pretty-print? false} [selector (variables theme)]))
