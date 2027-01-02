(ns stoating.zrs-site.stylesheet
  "zacharyrslade.com's own CSS (Garden data), after stoating.styles' base rules: the old site's Tailwind look, one
   group of rules per section, in views.cljc's order. Every class starts zrs-, so the rules sit beside other apps'
   (Portfolio loads them all).

   Two custom properties set on .zrs: --zrs-screen, a full screen's height (100vh; a Portfolio scene sets a fixed
   one, as its frame has no screen of its own), and --zrs-nav, the navigation bar's height (the hero starts under
   it)."
  (:require [clojure.string :as str]
            [garden.stylesheet :as stylesheet]))

(def theme
  "The site's colours over stoating.styles' defaults: the page is white, links and meters sky blue."
  {:color/accent "#0ea5e9"
   :color/background "#ffffff"
   :color/text "#0f172a"
   :color/border "#cbd5e1"})

(def ^:private color
  "Tailwind's colours, as the old site used them."
  {:white "#ffffff" :black "#000000"
   :slate-100 "#f1f5f9" :slate-200 "#e2e8f0" :slate-300 "#cbd5e1" :slate-400 "#94a3b8" :slate-500 "#64748b"
   :slate-600 "#475569" :slate-700 "#334155" :slate-900 "#0f172a"
   :sky-300 "#7dd3fc" :sky-500 "#0ea5e9" :rose-200 "#fecdd3" :rose-300 "#fda4af"})

(def ^:private round "9999px")

(defn- shadow
  [& layers]
  (str/join ", " layers))

(defn- at-least
  "`rules` for screens at least `px` wide: 640 (Tailwind's sm), 768 (md), 1024 (lg)."
  [px & rules]
  (stylesheet/at-media {:min-width (str px "px")} (vec rules)))

(def ^:private page
  [[:html {:scroll-behavior "smooth"}]
   [:.zrs {:--zrs-screen "100vh" :--zrs-nav "2.75rem" :overflow-x "clip"}]
   ;; Resets inside the page, with no specificity of their own (:where), so any zrs- class overrides them.
   [":where(.zrs) :where(ul)" {:list-style "none" :margin 0 :padding 0}]
   [":where(.zrs) :where(h1, h2, h3, h4, p)" {:margin 0}]
   [":where(.zrs) :where(img)" {:display "block" :max-width "100%"}]
   [:.zrs-container {:max-width "64rem" :margin "0 auto" :padding "0 0.5rem"}]
   [:.zrs-section {:position "relative" :scroll-margin-top "var(--zrs-nav)"}]
   [:.zrs-divider {:display "block" :width "100%" :height "auto"}]
   [:.zrs-visually-hidden {:position "absolute" :width "1px" :height "1px" :overflow "hidden"
                           :clip "rect(0 0 0 0)" :white-space "nowrap"}]
   [:.zrs-wide-only {:display "none"}]
   (at-least 768 [:.zrs-wide-only {:display "list-item"}])])

(def ^:private nav
  ;; Sticky over the hero: it takes no room (the negative margin), so the hero starts at the top behind it.
  [[:.zrs-nav {:position "sticky" :top 0 :z-index 50 :height "var(--zrs-nav)" :margin-bottom "calc(-1 * var(--zrs-nav))"
               :display "flex" :align-items "center" :justify-content "center"
               :background "rgba(15, 23, 42, 0.7)" :color (color :white) :font-size "1.125rem" :font-weight 600}]
   [:.zrs-nav-links {:display "flex" :align-items "center" :gap "0.25rem"}]
   [:.zrs-nav-link {:padding "0.25rem 0.5rem" :color "inherit" :text-decoration "none" :transition "color 300ms"}
    [:&:hover {:color (color :sky-300)}]]
   [:.zrs-nav-language {:display "block" :padding "0.25rem 0.5rem" :border-radius round
                        :background (color :slate-900) :color "inherit" :font-size "0.875rem" :text-transform "uppercase"
                        :text-decoration "none" :transition "all 200ms"}
    [:&:hover {:background (color :slate-100) :color (color :slate-900)}]]
   [".zrs-nav a:focus-visible" {:outline (str "2px solid " (color :sky-300)) :outline-offset "2px"}]])

(def ^:private hero
  [[:.zrs-hero {:background (color :slate-900)}]
   [:.zrs-hero-backdrop {:position "absolute" :inset "0 0 auto" :height "var(--zrs-screen)" :overflow "hidden"}
    [:div {:position "absolute" :inset 0 :transition "all 700ms ease-out"}]]
   [:.zrs-hero-pattern {:background "url('/images/circle.png')" :background-size "12vmin"}]
   [:.zrs-hero-sunset {:background "url('/images/sunset.webp') center / cover"}]
   [:.zrs-hero-fade {:background (str "linear-gradient(to top, " (color :slate-700) ", transparent 33%)")}]
   [:.zrs-hero-content {:position "relative" :min-height "var(--zrs-screen)" :padding-top "var(--zrs-nav)"
                        :display "flex" :flex-direction "column" :align-items "center" :justify-content "center"
                        :gap "0.5rem" :text-align "center"}]
   [:.zrs-hero-name {:font-size "2.25rem" :font-weight 700 :transition "color 700ms ease-out"}]
   [:.zrs-hero-text {:font-weight 700 :transition "color 700ms ease-out"}]
   [:.zrs-hero-portrait {:position "relative" :width "15rem" :height "15rem" :margin "2rem"}]
   [:.zrs-hero-blob {:position "absolute" :left "50%" :top "50%" :width "380px" :height "380px"
                     :transform "translate(-50%, -50%)" :opacity 0.3}]
   [:.zrs-hero-photo {:position "relative" :width "100%" :height "100%" :object-fit "cover" :border-radius round
                      :box-shadow (shadow "0 20px 25px -5px #000" "0 8px 10px -6px #000")}]
   [:.zrs-hero-links {:display "flex"}]
   [:.zrs-hero-link {:display "block" :padding "0.5rem" :font-size "3rem" :line-height 1 :color (color :black)
                     :opacity 0.7 :transition "all 300ms linear"}
    [:&:hover :&:focus-visible {:color (color :white) :opacity 1}]]
   ;; Over the links (the old site's peer-hover): the name goes white, the sunset fades to show the pattern, which
   ;; tightens; both slide to the hovered link's place.
   [".zrs-hero:has(.zrs-hero-links:hover)"
    [:.zrs-hero-name :.zrs-hero-text {:color (color :white)}]
    [:.zrs-hero-pattern {:background-size "9vmin"}]
    [:.zrs-hero-sunset {:opacity 0.2}]]
   (for [i (range 5)]
     [(str ".zrs-hero:has(.zrs-hero-links li:nth-child(" (inc i) ") a:hover)")
      [:.zrs-hero-pattern {:background-position-x (str (* -20 i) "%")}]
      [:.zrs-hero-sunset {:background-position-x (str (* 5 i) "%")}]])
   [:.zrs-hero-divider {:position "relative"}]
   (at-least 768
             [:.zrs-hero-name {:font-size "3.75rem"}]
             [:.zrs-hero-text {:font-size "1.25rem"}])])

(def ^:private about
  [[:.zrs-about {:padding-top "12rem" :background (color :slate-900) :color (color :slate-100)}]
   [:.zrs-about-content {:display "grid" :gap "2rem" :padding-bottom "13rem"}]
   [:.zrs-about-drawings {:display "none" :position "relative" :height "22rem"}
    [:svg {:position "absolute" :top 0 :left 0}]]
   [:.zrs-about-arrow {:width "22rem" :animation "zrs-spin 60s linear infinite"}]
   [:.zrs-about-gear {:width "13rem" :margin "4.5rem" :animation "zrs-spin 60s linear infinite reverse"}]
   [:.zrs-about-code {:width "17rem" :margin-top "2.5rem" :animation "zrs-pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite"}]
   [:.zrs-about-title {:padding-bottom "2rem" :font-size "1.875rem" :font-weight 700 :color (color :slate-400)}
    ["&::first-letter" {:text-transform "uppercase"}]]
   [:.zrs-about-description {:padding-bottom "2rem"}]
   [:.zrs-about-items {:display "grid" :gap "1rem" :margin 0}]
   [:.zrs-about-item {:display "flex" :align-items "baseline" :gap "0.5rem"}
    [:dt {:font-weight 700 :color (color :slate-400)}
     ["&::first-letter" {:text-transform "uppercase"}]]
    [:dd {:margin 0}]]
   (at-least 640 [:.zrs-about-items {:grid-template-columns "1fr 1fr"}])
   (at-least 1024
             [:.zrs-about-content {:grid-template-columns "1fr 2fr"}]
             [:.zrs-about-drawings {:display "block"}])])

(def ^:private resume
  [[:.zrs-resume {:padding-top "3rem" :background (color :white)}]
   [:.zrs-resume-card {:max-width "72rem" :margin "2.5rem auto" :padding 0 :display "grid" :overflow "hidden"
                       :border-radius "0.75rem"
                       :box-shadow (shadow (str "0 10px 15px -3px " (color :slate-700))
                                           (str "0 4px 6px -4px " (color :slate-700)))}]
   ;; The facts column
   [:.zrs-resume-side {:display "none" :padding "2.5rem 0.5rem 1rem" :background (color :slate-700)
                       :color (color :white)}]
   [:.zrs-resume-photo {:width "100%" :max-width "18rem" :height "auto" :padding "0 1rem 1rem" :border-radius round}]
   [:.zrs-resume-facts {:padding "0.5rem"}
    [:h3 {:padding "0.5rem" :font-size "1.25rem" :font-weight 700}]
    [:p {:padding "0 0.5rem"}]]
   [:.zrs-fact {:display "flex" :align-items "center" :gap "0.5rem" :padding "0.5rem" :font-size "1.125rem"}
    [:.icon {:color (color :slate-400) :font-size "1.25rem"}]]
   [:.zrs-fact-note {:font-weight 600 :color (color :slate-400)}]
   [:.zrs-fact-link {:color (color :white) :text-decoration "none" :border-radius "0.375rem"
                     :transition "background 200ms ease-in-out"}
    [:&:hover {:background (color :slate-900)}]
    [:&:hover [:.icon {:color (color :white)}]]]
   [:.zrs-resume-school {:font-size "1.125rem"}]
   [:.zrs-resume-minors {:padding-left "1.5rem" :font-size "0.875rem" :font-style "italic" :color (color :slate-300)}]
   ;; The story column
   [:.zrs-resume-main {:display "grid" :align-content "start"}]
   [:.zrs-resume-name {:padding "1rem" :background (color :slate-600) :color (color :white) :font-size "2.25rem"
                       :font-weight 700}]
   [:.zrs-resume-summary {:padding "1rem" :background (color :slate-500) :color (color :white) :font-size "1.125rem"
                          :font-style "italic"}]
   [:.zrs-resume-experience {:display "grid" :gap "1rem" :padding "1rem" :background (color :slate-200)}]
   [:.zrs-resume-company
    [:h4 {:font-size "1.25rem" :font-weight 700}]]
   [:.zrs-resume-role {:font-weight 500}]
   [:.zrs-resume-position [:ul {:font-size "0.875rem" :font-weight 300}]]
   [:.zrs-resume-skills {:display "grid" :gap "1rem" :padding "1rem" :background (color :slate-300)}]
   [:.zrs-resume-skill-group
    [:h4 {:padding-left "2rem" :font-size "1.125rem" :font-weight 700}]]
   [:.zrs-resume-skill {:padding-top "0.25rem"}
    [:p {:padding-left "0.25rem" :font-weight 600}]
    [:.meter {:background "transparent"}]
    [:.meter-fill {:background (color :slate-500)}]]
   (at-least 640 [:.zrs-resume-skill-group [:h4 {:padding-left "4rem"}]])
   (at-least 768
             [:.zrs-resume-card {:grid-template-columns "1fr 2fr"}]
             [:.zrs-resume-side {:display "block"}]
             [:.zrs-resume-skills {:grid-template-columns "1fr 1fr"}])
   (at-least 1024 [:.zrs-resume-card {:grid-template-columns "1fr 3fr"}])])

(def ^:private stoating
  ;; The sky (fixed: it stays as the page scrolls), pale blue at the top and pink at the bottom, the stoats' canvas
  ;; over it, the link in the middle.
  [[:.zrs-stoating {:height "var(--zrs-screen)" :display "grid" :place-items "center" :overflow "hidden"
                    :background (str "linear-gradient(to bottom, " (color :sky-300) ", transparent 16rem), "
                                     "linear-gradient(to top, " (color :rose-200) ", transparent 8rem), "
                                     "url('/images/sky.webp') center / cover fixed")}]
   [:.zrs-stoating-canvas {:position "absolute" :inset 0 :width "100%" :height "100%"}]
   [:.zrs-stoating-link {:position "relative" :max-width "calc(100% - 2rem)" :padding "2.5rem" :border-radius "1rem"
                         :background "rgba(0, 0, 0, 0.5)" :color (color :white) :font-size "1.5rem" :text-align "center"
                         :text-decoration "none" :transition "all 300ms"}
    [:&:hover :&:focus-visible {:background "rgba(255, 255, 255, 0.9)" :color (color :black)}]]])

(def ^:private contact
  [[:.zrs-contact {:background (color :rose-200)}]
   [:.zrs-contact-content {:padding-top "3rem" :padding-bottom "2.5rem"}]
   [:.zrs-contact-title {:display "flex" :align-items "center" :gap "0.5rem" :font-size "2.25rem" :font-weight 400}]
   [:.zrs-contact-links {:padding "1rem 0"}
    [:a {:display "flex" :align-items "center" :gap "0.5rem" :padding "0.25rem 0" :color "inherit"
         :font-size "1.875rem" :text-decoration "none" :transition "color 300ms ease-in-out"}
     [:&:hover {:color (color :sky-500)}]]]
   (at-least 768 [:.zrs-contact-content {:padding-left "15rem"}])])

(def ^:private footer
  [[:.zrs-footer {:background (color :slate-700) :color (color :slate-900)}]
   [:.zrs-footer-content {:display "grid" :gap "1rem" :align-items "center" :justify-items "center"
                          :padding-top "2.5rem" :padding-bottom "2.5rem"}]
   [:.zrs-footer-photo :.zrs-footer-links {:width "10rem" :height "10rem" :border-radius round :opacity 0.6
                                           :box-shadow "0 25px 50px -12px #000"}]
   [:.zrs-footer-photo {:display "none" :object-fit "cover"}]
   [:.zrs-footer-signature {:width "100%" :height "auto" :opacity 0.7}]
   [:.zrs-footer-links {:display "flex" :flex-direction "column" :justify-content "center" :padding-left "2.5rem"
                        :background (color :slate-100) :transition "opacity 300ms"}
    [:&:hover {:opacity 0.8}]
    [:a {:display "flex" :align-items "center" :gap "0.5rem" :color "inherit" :text-decoration "none"}
     [:&:hover {:color (color :rose-300)}]]]
   [:.zrs-footer-credits {:padding "0 0.5rem 1rem" :color (color :slate-400) :font-size "0.75rem" :text-align "center"}]
   (at-least 768
             [:.zrs-footer-content {:grid-template-columns "10rem 1fr 10rem"}]
             [:.zrs-footer-photo {:display "block"}])])

(def ^:private motion
  [(stylesheet/at-keyframes "zrs-spin" [:from {:transform "rotate(0deg)"}] [:to {:transform "rotate(360deg)"}])
   (stylesheet/at-keyframes "zrs-pulse" [:50% {:opacity 0.5}])
   (stylesheet/at-media {:prefers-reduced-motion "reduce"}
                        [[:html {:scroll-behavior "auto"}]
                         [:.zrs-about-drawings [:svg {:animation "none"}]]])])

(def rules
  "The site's rules, after stoating.styles' base rules."
  (concat page nav hero about resume stoating contact footer motion))
