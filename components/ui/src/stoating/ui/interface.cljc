(ns stoating.ui.interface
  "Building blocks for pages, as Replicant hiccup (https://replicant.fun): plain data, rendered in the browser
   (replicant.dom) or to HTML at build time (replicant.string). They know nothing of any app: text and actions
   come in as data. An action is a Nexus action vector, e.g. [:counter/inc], dispatched on click in the browser.

   (ui/page {:title \"Demos\" :nav [{:href \"/\" :label \"Home\"}]}
     (ui/card {:title \"Counter\"}
       [:p \"Clicked \" 3 \" times\"]
       (ui/button {:label \"+1\" :actions [[:counter/inc]]})))"
  (:require [stoating.ui.elements :as elements]))

(defn page
  "A whole page: a header with `opts`' :title and :nav links ({:href :label :current?}), then `content`."
  [opts & content]
  (apply elements/page opts content))

(defn card
  "A titled box (`opts`' :title, optional) around `content`."
  [opts & content]
  (apply elements/card opts content))

(defn button
  "A button: `opts`' :label, :actions (Nexus actions run on click), :variant (:primary, default, or :quiet),
   :disabled?."
  [opts]
  (elements/button opts))

(defn link
  "A link: `opts`' :href and :label; :external? opens it in a new tab, safely."
  [opts]
  (elements/link opts))

(defn stack
  "`content` stacked vertically with even spacing."
  [& content]
  (apply elements/stack content))
