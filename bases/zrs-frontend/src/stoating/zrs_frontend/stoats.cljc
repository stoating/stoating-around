(ns stoating.zrs-frontend.stoats
  "The stoats' movement, as data: each critter drifts in a straight line and turns back at the section's edges, as
   on the old site. Pure functions, so they run and test on the JVM too; core.cljs draws them.

   A critter (from the page, content/stoating): {:id :src :width :height :scale :edges {:left :right :top :bottom}},
   its drawn size (:width and :height times :scale) and how far past each edge it may go (its picture has empty
   margins). Moving, it also has :x :y (px) and :vx :vy (px per frame).")

(defn size
  "The critter's drawn width and height."
  [{:keys [width height scale]}]
  [(* width scale) (* height scale)])

(defn start
  "The critter at the top left corner, heading diagonally away at a random speed: `rand` gives a number in [0, 1)."
  [critter rand]
  (let [speed #(* (if (< (rand) 0.5) -1 1) (+ 0.5 (* 1.25 (rand))))]
    (assoc critter :x 0 :y 0 :vx (speed) :vy (speed))))

(defn- limits
  "How far the critter may go, [min-x max-x min-y max-y], in a `w` by `h` area."
  [{:keys [width height scale] {:keys [left right top bottom]} :edges} w h]
  [(* left scale) (- w (* (+ width right) scale))
   (* top scale) (- h (* (- height bottom) scale))])

(defn step
  "The critter one frame on, in a `w` by `h` area: moved, and turned back where it passed an edge."
  [critter w h]
  (let [{:keys [x y] :as moved} (-> critter (update :x + (:vx critter)) (update :y + (:vy critter)))
        [min-x max-x min-y max-y] (limits critter w h)]
    (cond
      (or (< x min-x) (> x max-x)) (update moved :vx -)
      (or (< y min-y) (> y max-y)) (update moved :vy -)
      :else moved)))
