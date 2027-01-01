(ns stoating.stoating-frontend.actions
  "stoating's actions: pure functions of the state (and their arguments) to the actions that change it. cljc, so
   they run and test in the JVM REPL as well as in the browser.")

(defn counter-inc
  [state]
  [[:store/assoc-in [:counter] (inc (:counter state 0))]])

(defn counter-reset
  [_state]
  [[:store/assoc-in [:counter] 0]])

(defn ping
  [_state]
  [[:store/assoc-in [:ping] {:status :loading}]
   [:http/get-json "/api/ping" :ping/loaded]])

(defn ping-loaded
  [_state data error]
  [[:store/assoc-in [:ping] (if error
                              {:status :failed :error error}
                              {:status :loaded :data data})]])

(def actions
  {:counter/inc counter-inc
   :counter/reset counter-reset
   :ping/start ping
   :ping/loaded ping-loaded})
