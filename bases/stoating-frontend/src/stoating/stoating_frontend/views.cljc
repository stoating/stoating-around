(ns stoating.stoating-frontend.views
  "stoating's pages: the state in, hiccup out (stoating.ui's building blocks). cljc: a view renders in the browser
   and, for tests and Portfolio-style previews, to a string in the JVM."
  (:require [stoating.ui.interface :as ui]))

(defn- counter-card
  [{:keys [counter]}]
  (ui/card {:title "Counter"}
           [:p "Clicked " [:strong (or counter 0)] " times. It lives in the browser only."]
           [:div.stack
            (ui/button {:label "+1" :actions [[:counter/inc]]})
            (ui/button {:label "Reset" :variant :quiet :actions [[:counter/reset]]})]))

(defn- ping-text
  [{:keys [status data error]}]
  (case status
    :loading "Asking the backend..."
    :loaded (str "The backend answered; it has been pinged " (:visits data) " times (kept in Datomic).")
    :failed (str "No answer: " error)
    "Not asked yet."))

(defn- ping-card
  [{:keys [ping]}]
  (ui/card {:title "Backend"}
           [:p (ping-text ping)]
           (ui/button {:label "Ping the backend" :actions [[:ping/start]]
                       :disabled? (= :loading (:status ping))})))

(defn app
  [state]
  (ui/page {:title "stoating" :nav [{:href "/" :label "Demos" :current? true}]}
           (ui/stack (counter-card state)
                     (ping-card state))))
