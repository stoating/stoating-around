(ns stoating.stoating-frontend.views-scenes
  "stoating's app, in the states its store goes through."
  (:require [portfolio.replicant :refer-macros [defscene]]
            [stoating.stoating-frontend.views :as views]))

(defscene fresh
  (views/app {}))

(defscene counted
  (views/app {:counter 7}))

(defscene pinging
  (views/app {:counter 2 :ping {:status :loading}}))

(defscene pinged
  (views/app {:counter 2 :ping {:status :loaded :data {:visits 42}}}))

(defscene ping-failed
  (views/app {:ping {:status :failed :error "the backend is down"}}))
