(ns stoating.zrs-site.views
  "zacharyrslade.com's page as hiccup: one function per section, each of the page's content for one language
   (content/page). Rendered to HTML at build time; it reads and works without JavaScript, which only adds the stoats
   (stoating.zrs-frontend). Its look is the old site's, in stylesheet.clj.

   Every section is a <section class=\"zrs-section zrs-<name>\"> holding a .zrs-container (its content, centred),
   then the divider to the next section. Classes are zrs- and BEM-ish: .zrs-<section>-<part>."
  (:require [clojure.string :as str]
            [stoating.ui.interface :as ui]
            [stoating.zrs-site.content :as content]
            [stoating.zrs-site.icons :as icons]
            [stoating.zrs-site.shapes :as shapes]))

;; Pieces

(defn- icon
  [id & [label]]
  (ui/icon (cond-> {:icon (icons/by-id id)} label (assoc :label label))))

(defn- external?
  [href]
  (boolean (re-find #"^https?://" href)))

(defn- link-attrs
  "A link's attributes: another site opens in a new tab, safely."
  [href & [class]]
  (cond-> {:href href}
    class (assoc :class class)
    (external? href) (assoc :target "_blank" :rel "noopener noreferrer")))

(defn- links-for
  "The content's links that show in `place` (:hero or :profiles)."
  [links place]
  (filter #(contains? (:shows %) place) links))

(defn- email-and-profiles
  "The email link, then each profile: [:li [:a icon label]], for a list."
  [email links]
  (cons [:li [:a (link-attrs (str "mailto:" email)) (icon :email) "Email"]]
        (for [{:keys [href label] id :icon} (links-for links :profiles)]
          [:li [:a (link-attrs href) (icon id) label]])))

;; The dividers between sections: layers of shapes from back to front, each morphing between its two forms.

(def ^:private dividers
  {:hero {:view-box "0 0 900 200"
          :layers [[shapes/hero-wave-1-1 shapes/hero-wave-1-2 "#102030" 10000]
                   [shapes/hero-wave-2-1 shapes/hero-wave-2-2 "#182839" 9000]
                   [shapes/hero-wave-3-1 shapes/hero-wave-3-2 "#213042" 8000]
                   [shapes/hero-wave-4-1 shapes/hero-wave-4-2 "#2a384b" 7000]
                   [shapes/hero-wave-5-1 shapes/hero-wave-5-2 "#334155" 6000]]}
   :about {:view-box "0 0 900 200"
           :layers [[shapes/about-wave-1-1 shapes/about-wave-1-2 "#ffffff" 10000]
                    [shapes/about-wave-2-1 shapes/about-wave-2-2 "#bebfc4" 9000]
                    [shapes/about-wave-3-1 shapes/about-wave-3-2 "#8e909a" 8000]
                    [shapes/about-wave-4-1 shapes/about-wave-4-2 "#616472" 7000]
                    [shapes/about-wave-5-1 shapes/about-wave-5-2 "#373c4d" 6000]
                    [shapes/about-wave-6-1 shapes/about-wave-6-2 "#0f172a" 6000]]}
   :resume {:view-box "0 0 900 150"
            :layers [[shapes/resume-peak-1-1 shapes/resume-peak-1-2 "#e0f0fe" 10000]
                     [shapes/resume-peak-2-1 shapes/resume-peak-2-2 "#cce8fe" 11000]
                     [shapes/resume-peak-3-1 shapes/resume-peak-3-2 "#b5e1fe" 12000]
                     [shapes/resume-peak-4-1 shapes/resume-peak-4-2 "#9bdafd" 13000]
                     [shapes/resume-peak-5-1 shapes/resume-peak-5-2 "#7dd3fc" 6000]]}
   :contact {:view-box "0 0 900 30"
             :layers [[shapes/contact-wave1 nil "#334155"]]}})

(defn- divider
  [section]
  (let [{:keys [view-box layers]} (dividers section)]
    (ui/morphing-svg {:class ["zrs-divider" (str "zrs-" (name section) "-divider")]
                      :view-box view-box
                      :layers (for [[from to fill duration-ms] layers]
                                {:paths (remove nil? [from to]) :fill fill :duration-ms duration-ms})})))

;; The navigation

(defn navbar
  [{:keys [lang nav]}]
  (let [{other :lang path :path} (first (remove #(= lang (:lang %)) content/languages))]
    [:nav.zrs-nav
     [:ul.zrs-nav-links
      (for [{:keys [id label wide-only?]} nav]
        [:li {:class (when wide-only? "zrs-wide-only")} [:a.zrs-nav-link {:href (str "#" id)} label]])
      [:li [:a.zrs-nav-language {:href path :hreflang (name other) :lang (name other)} (name other)]]]]))

;; The hero

(defn hero
  [{:keys [hero links]}]
  (let [{:keys [name text photo]} hero]
    [:section#hero.zrs-section.zrs-hero
     ;; Back to front: the pattern shows where the sunset fades (over a link); the fade darkens the bottom.
     [:div.zrs-hero-backdrop
      [:div.zrs-hero-pattern]
      [:div.zrs-hero-sunset]
      [:div.zrs-hero-fade]]
     [:div.zrs-container.zrs-hero-content
      [:h1.zrs-hero-name name]
      [:p.zrs-hero-text text]
      [:div.zrs-hero-portrait
       (ui/morphing-svg {:class "zrs-hero-blob" :view-box "0 0 380 380"
                         :layers [{:paths [shapes/hero-blob1 shapes/hero-blob2] :fill "#000000" :duration-ms 12000
                                   :transform "translate(188.345 184.481)"}]})
       [:img.zrs-hero-photo {:src (:src photo) :alt (:alt photo) :width 240 :height 240}]]
      [:ul.zrs-hero-links
       (for [{:keys [href label] id :icon} (links-for links :hero)]
         [:li [:a (assoc (link-attrs href "zrs-hero-link") :title label) (icon id label)]])]]
     (divider :hero)]))

;; About

(def ^:private drawings
  "The about section's turning arrow, gear and code sign: path data drawn upside down (the old SVGs' transform)."
  [{:class "zrs-about-arrow" :view-box "-5 -10 865 970" :fill "#373c4d" :flip 961
    :paths [shapes/about-arrow-1 shapes/about-arrow-2 shapes/about-arrow-3]}
   {:class "zrs-about-gear" :view-box "0 0 340 340" :fill "#8e909a" :flip 340
    :paths [shapes/about-gear]}
   {:class "zrs-about-code" :view-box "-488 -80 1100 350" :fill "#bebfc4" :flip 280
    :paths [shapes/about-code-1 shapes/about-code-2 shapes/about-code-3]}])

(defn about
  [{:keys [about]}]
  (let [{:keys [title description items]} about]
    [:section#about.zrs-section.zrs-about
     [:div.zrs-container.zrs-about-content
      [:div.zrs-about-drawings {:aria-hidden "true"}
       (for [{:keys [class view-box fill flip paths]} drawings]
         (ui/morphing-svg {:class class :view-box view-box
                           :layers (for [path paths]
                                     {:paths [path] :fill fill :transform (str "translate(0 " flip ") scale(0.1 -0.1)")})}))]
      [:div.zrs-about-text
       [:h2.zrs-about-title title ":"]
       [:p.zrs-about-description description]
       [:dl.zrs-about-items
        (for [{:keys [value] id :icon item-title :title} items]
          [:div.zrs-about-item (icon id) [:dt item-title ":"] [:dd value]])]]]
     (divider :about)]))

;; The résumé: a card, facts on the left (wide screens only), the story on the right

(defn- fact
  ([id text] (fact id text nil))
  ([id text note]
   [:li.zrs-fact (icon id) [:span text] (when note [:em.zrs-fact-note note])]))

(defn- facts
  [title & items]
  [:div.zrs-resume-facts
   [:h3 title]
   (into [:ul] items)])

(defn- resume-side
  [{:keys [resume links]}]
  (let [{:keys [photo contact links-title education languages interests]} resume
        {:keys [address phone email]} contact]
    [:aside.zrs-resume-side
     [:img.zrs-resume-photo {:src (:src photo) :alt (:alt photo) :width 300 :height 300}]
     (facts (:title contact)
            (fact :map-marker address)
            (fact :phone (str (:label phone) ": " (:number phone)))
            [:li [:a.zrs-fact.zrs-fact-link {:href (str "mailto:" email)} (icon :envelope) [:span email]]])
     (apply facts links-title
            (for [{:keys [href label] id :icon} (links-for links :profiles)]
              [:li [:a (link-attrs href ["zrs-fact" "zrs-fact-link"]) (icon id) [:span label]]]))
     [:div.zrs-resume-facts
      [:h3 (:title education)]
      [:p.zrs-resume-school (:school education)]
      [:p.zrs-resume-degree (:degree education)]
      [:p.zrs-resume-minors (str/join ", " (:minors education))]
      [:ul
       (fact :book (:scores education))
       (fact :map-marker (:location education))
       (fact :calendar (:graduated education))]]
     (apply facts (:title languages)
            (for [{:keys [name level] id :icon} (:items languages)]
              (fact id name level)))
     (apply facts (:title interests)
            (for [{:keys [name] id :icon} (:items interests)]
              (fact id name)))]))

(defn- resume-main
  [{:keys [resume]}]
  (let [{:keys [name summary experience skills]} resume
        top (:max-level skills)]
    [:div.zrs-resume-main
     [:h2.zrs-resume-name name]
     [:p.zrs-resume-summary summary]
     [:div.zrs-resume-experience
      [:h3.zrs-visually-hidden (:title experience)]
      (for [{:keys [company positions]} (:companies experience)]
        [:article.zrs-resume-company
         [:h4 company]
         (for [{:keys [title location dates highlights]} positions]
           [:div.zrs-resume-position
            [:p.zrs-resume-role title ", " location ", " dates]
            [:ul (for [highlight highlights] [:li highlight])]])])]
     [:div.zrs-resume-skills
      [:h3.zrs-visually-hidden (:title skills)]
      (for [{group-skills :skills group-name :name} (:groups skills)]
        [:div.zrs-resume-skill-group
         [:h4 group-name]
         (for [{:keys [name level]} group-skills]
           [:div.zrs-resume-skill
            [:p name]
            (ui/meter {:value level :max top :label (str name ": " level "/" top)})])])]]))

(defn resume
  [page]
  [:section#resume.zrs-section.zrs-resume
   [:div.zrs-container.zrs-resume-card
    (resume-side page)
    (resume-main page)]
   (divider :resume)])

;; Stoating: the stoats run here (stoating.zrs-frontend draws them on the canvas)

(defn stoating
  [{:keys [stoating]}]
  (let [{:keys [link critters]} stoating]
    [:section#stoating.zrs-section.zrs-stoating
     [:canvas.zrs-stoating-canvas {:aria-hidden "true"}]
     [:a (link-attrs (:href link) "zrs-stoating-link") (:label link)]
     ;; For the script: each critter's picture, and its size and edges as data attributes.
     [:div {:hidden true}
      (for [{:keys [id src width height scale] {:keys [left right top bottom]} :edges} critters]
        [:img.zrs-stoating-critter {:src src :alt "" :data-id id :data-width width :data-height height
                                    :data-scale scale :data-left left :data-right right :data-top top
                                    :data-bottom bottom}])]]))

;; Contact

(defn contact
  [{:keys [contact email links]}]
  [:section#contact.zrs-section.zrs-contact
   [:div.zrs-container.zrs-contact-content
    [:h2.zrs-contact-title (icon :email) (:title contact)]
    [:ul.zrs-contact-links (email-and-profiles email links)]]
   (divider :contact)])

;; The footer

(defn footer
  [{:keys [footer email links]}]
  (let [{:keys [photo signature credits]} footer]
    [:footer.zrs-footer
     [:div.zrs-container.zrs-footer-content
      [:img.zrs-footer-photo {:src (:src photo) :alt (:alt photo) :width 160 :height 160}]
      [:img.zrs-footer-signature {:src (:src signature) :alt (:alt signature) :width 500 :height 200}]
      [:ul.zrs-footer-links (email-and-profiles email links)]]
     [:p.zrs-footer-credits credits]]))

;; The page

(defn home
  "The whole page's body for `lang`."
  [lang]
  (let [page (content/page lang)]
    [:div.zrs
     (navbar page)
     [:main
      (hero page)
      (about page)
      (resume page)
      (stoating page)
      (contact page)]
     (footer page)]))

(defn document
  "A whole HTML document around `body` (hiccup), for `lang`."
  [lang body]
  (let [{:keys [site]} (content/page lang)
        {:keys [title description url]} site
        here (:path (first (filter #(= lang (:lang %)) content/languages)))]
    [:html {:lang (name lang)}
     [:head
      [:meta {:charset "utf-8"}]
      [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
      [:title title]
      [:meta {:name "description" :content description}]
      [:meta {:property "og:title" :content title}]
      [:meta {:property "og:description" :content description}]
      [:meta {:property "og:url" :content (str url here)}]
      [:meta {:property "og:image" :content (str url "/images/zack-look-down-bw-02.webp")}]
      [:meta {:property "og:type" :content "website"}]
      (for [{other :lang path :path} content/languages]
        [:link {:rel "alternate" :hreflang (name other) :href (str url path)}])
      [:link {:rel "apple-touch-icon" :sizes "180x180" :href "/apple-touch-icon.png"}]
      [:link {:rel "icon" :type "image/png" :sizes "32x32" :href "/favicon-32x32.png"}]
      [:link {:rel "icon" :type "image/png" :sizes "16x16" :href "/favicon-16x16.png"}]
      [:link {:rel "manifest" :href "/site.webmanifest"}]
      [:link {:rel "stylesheet" :href "/app.css"}]
      [:script {:src "/js/main.js" :defer true}]]
     [:body body]]))
