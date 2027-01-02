(ns stoating.zrs-frontend.stoats-test
  (:require [clojure.test :refer [deftest is testing]]
            [stoating.zrs-frontend.stoats :as stoats]))

(def ^:private stoat
  {:id "stoat" :width 100 :height 50 :scale 0.5 :edges {:left -20 :right 0 :top 0 :bottom 0}})

(deftest starts-in-the-corner-at-a-speed-between-half-and-one-and-three-quarters
  (let [started (stoats/start stoat (constantly 0.9))]
    (is (= [0 0] ((juxt :x :y) started)))
    (is (= [1.625 1.625] ((juxt :vx :vy) started)))
    (is (= [-0.5 -0.5] ((juxt :vx :vy) (stoats/start stoat (constantly 0)))))))

(deftest drifts-and-turns-back-at-the-edges
  (let [moving (assoc stoat :x 10 :y 10 :vx 2 :vy 1)]
    (testing "inside: it moves"
      (is (= [12 11 2 1] ((juxt :x :y :vx :vy) (stoats/step moving 400 300)))))
    (testing "past the right edge (the area's width less its drawn width): it turns"
      (is (= -2 (:vx (stoats/step (assoc moving :x 349) 400 300)))))
    (testing "its picture's empty margin may go past the left edge: -20 at scale 0.5 is -10"
      (is (= 2 (:vx (stoats/step (assoc moving :x -9 :vx -2) 400 300))))
      (is (= -1 (:vx (stoats/step (assoc moving :x -8 :vx -1) 400 300)))))
    (testing "past the bottom: it turns back up"
      (is (= -1 (:vy (stoats/step (assoc moving :y 275) 400 300)))))))
