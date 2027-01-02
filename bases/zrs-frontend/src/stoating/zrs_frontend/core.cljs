(ns stoating.zrs-frontend.core
  "zacharyrslade.com's only script: the stoats on the Stoating section's canvas. The page works without it. It reads
   the critters from the section's hidden images (their sizes in data attributes, written by the page), animates only while the section is on
   screen, and draws them still when the visitor prefers reduced motion."
  (:require [stoating.zrs-frontend.stoats :as stoats]))

(defonce ^:private state (atom nil))

(defn- fit!
  "Sizes the canvas's pixels to its box (sharp on high-density screens); its size in CSS pixels."
  [canvas]
  (let [ratio (or js/window.devicePixelRatio 1)
        w (.-clientWidth canvas)
        h (.-clientHeight canvas)]
    (set! (.-width canvas) (* w ratio))
    (set! (.-height canvas) (* h ratio))
    (.setTransform (.getContext canvas "2d") ratio 0 0 ratio 0 0)
    [w h]))

(defn- draw!
  [{:keys [canvas images critters size]}]
  (let [context (.getContext canvas "2d")
        [w h] size]
    (.clearRect context 0 0 w h)
    (doseq [{:keys [id x y] :as critter} critters
            :let [image (images id)
                  [cw ch] (stoats/size critter)]
            :when (and image (.-complete image))]
      (.drawImage context image x y cw ch))))

(defn- frame!
  []
  (let [{:keys [running? size]} @state]
    (when running?
      (swap! state update :critters (fn [critters] (mapv #(apply stoats/step % size) critters)))
      (draw! @state)
      (js/requestAnimationFrame frame!))))

(defn- animate!
  [running?]
  (let [was (:running? @state)]
    (swap! state assoc :running? running?)
    (when (and running? (not was))
      (js/requestAnimationFrame frame!))))

(defn- reduced-motion?
  []
  (.-matches (js/window.matchMedia "(prefers-reduced-motion: reduce)")))

(defn- critter
  "A critter from its image's data attributes."
  [image]
  (let [data (.-dataset image)
        number #(js/parseFloat (aget data %))]
    {:id (.-id data) :width (number "width") :height (number "height") :scale (number "scale")
     :edges {:left (number "left") :right (number "right") :top (number "top") :bottom (number "bottom")}}))

(defn init
  []
  (when-let [canvas (js/document.querySelector ".zrs-stoating-canvas")]
    (let [pictures (vec (js/document.querySelectorAll ".zrs-stoating-critter"))
          critters (mapv critter pictures)
          still? (reduced-motion?)
          redraw! #(when-not (:running? @state) (draw! @state))]
      (doseq [picture pictures] (.addEventListener picture "load" redraw!))
      (reset! state {:canvas canvas
                     :size (fit! canvas)
                     :critters (mapv #(stoats/start % rand) critters)
                     :images (zipmap (map :id critters) pictures)})
      (when still?
        ;; Spread them out once, instead of all in the corner.
        (swap! state update :critters
               (fn [cs] (let [[w h] (:size @state)]
                          (mapv #(assoc % :x (* (rand) 0.6 w) :y (* (rand) 0.6 h)) cs)))))
      (.addEventListener js/window "resize" (fn [] (swap! state assoc :size (fit! canvas)) (redraw!)))
      (if still?
        (redraw!)
        (.observe (js/IntersectionObserver. (fn [entries] (animate! (.-isIntersecting (aget entries 0)))))
                  canvas)))))
