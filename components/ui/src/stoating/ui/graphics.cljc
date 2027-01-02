(ns stoating.ui.graphics
  (:require [clojure.string :as str]))

(defn classes
  "`base` and `more`: a class, a string of classes, or a collection of them. The browser takes a class at a time, so
   a string with spaces is split."
  [base more]
  (into [base] (comp (mapcat #(if (string? %) (str/split % #"\s+") [%])) (remove #{""}))
        (if (or (string? more) (keyword? more)) [more] more)))

(defn icon
  [{:keys [icon label class]}]
  (let [{:keys [view-box children]} icon]
    (into [:svg (cond-> {:class (classes "icon" class)
                         :viewBox view-box
                         :fill "currentColor"
                         :focusable "false"}
                  label (assoc :role "img" :aria-label label)
                  (not label) (assoc :aria-hidden "true"))]
          children)))

(defn- layer
  [{:keys [paths fill duration-ms transform]}]
  (let [path [:path {:d (first paths) :fill fill}
              (when (next paths)
                [:animate {:attributeName "d"
                           :dur (str duration-ms "ms")
                           :repeatCount "indefinite"
                           :values (str/join ";" (conj (vec paths) (first paths)))}])]]
    (if transform
      [:g {:transform transform} path]
      path)))

(defn morphing-svg
  [{:keys [view-box layers class preserve-aspect-ratio]}]
  (into [:svg (cond-> {:class (classes "morphing-svg" class)
                       :viewBox view-box
                       :aria-hidden "true"
                       :focusable "false"}
                preserve-aspect-ratio (assoc :preserveAspectRatio preserve-aspect-ratio))]
        (map layer layers)))

(defn meter
  [{:keys [value max label]}]
  [:div.meter {:role "meter" :aria-label label :aria-valuemin 0 :aria-valuemax max :aria-valuenow value}
   [:div.meter-fill {:style {:width (str (Math/round (* 100.0 (/ value max))) "%")}}]])
