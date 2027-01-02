(ns stoating.ui.interface
  "Building blocks for pages, as Replicant hiccup (https://replicant.fun): plain data, rendered in the browser
   (replicant.dom) or to HTML at build time (replicant.string). They know nothing of any app: text and actions
   come in as data. An action is a Nexus action vector, e.g. [:counter/inc], dispatched on click in the browser.

   (ui/page {:title \"Demos\" :nav [{:href \"/\" :label \"Home\"}]}
     (ui/card {:title \"Counter\"}
       [:p \"Clicked \" 3 \" times\"]
       (ui/button {:label \"+1\" :actions [[:counter/inc]]})))"
  (:require [stoating.ui.elements :as elements]
            [stoating.ui.graphics :as graphics]))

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

(defn icon
  "An inline SVG icon, as tall as the text around it and in its colour. `opts`' :icon is the drawing, {:view-box
   \"0 0 512 512\" :children [[:path {:d \"...\"}]]}; :label names it for screen readers (without one it is
   decoration, hidden from them); :class adds classes (one, or a collection)."
  [opts]
  (graphics/icon opts))

(defn morphing-svg
  "A decorative SVG of layered shapes, drawn in order, each morphing through its :paths and back, forever (SVG's own
   animation: no JavaScript). `opts`: :view-box, :layers [{:paths [\"M0 0...\" \"M0 1...\"] :fill \"#123\"
   :duration-ms 8000 :transform \"translate(10 10)\"}] (one path: it stays still), :preserve-aspect-ratio, :class (one, or a collection)."
  [opts]
  (graphics/morphing-svg opts))

(defn meter
  "A bar filled to :value of :max, e.g. a skill's level; :label names it for screen readers."
  [opts]
  (graphics/meter opts))
