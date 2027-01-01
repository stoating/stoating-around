(ns stoating.ui.elements)

(defn- nav-item
  [{:keys [href label current?]}]
  [:li [:a (cond-> {:href href :class "nav-link"}
             current? (assoc :aria-current "page"))
        label]])

(defn page
  [{:keys [title nav]} & content]
  [:div.page
   [:header.page-header
    [:h1.page-title title]
    (when (seq nav)
      [:nav [:ul.nav (map nav-item nav)]])]
   (into [:main.page-main] content)])

(defn card
  [{:keys [title]} & content]
  (into [:section.card (when title [:h2.card-title title])] content))

(defn button
  [{:keys [label actions variant disabled?] :or {variant :primary}}]
  [:button (cond-> {:type "button"
                    :class ["button" (str "button-" (name variant))]}
             (seq actions) (assoc :on {:click actions})
             disabled? (assoc :disabled true))
   label])

(defn link
  [{:keys [href label external?]}]
  [:a (cond-> {:href href :class "link"}
        external? (assoc :target "_blank" :rel "noopener noreferrer"))
   label])

(defn stack
  [& content]
  (into [:div.stack] content))
