(ns stoating.dispatch.core
  (:require #?(:cljs [replicant.dom :as r])
            [nexus.core :as nexus]))

(defn- store-assoc-in
  [_ctx store path value]
  (swap! store assoc-in path value))

(defn- dissoc-in
  "`m` without the key at the end of `path` (update-in with an empty path would work on (get m nil), not m)."
  [m path]
  (let [[k & parents] (reverse path)]
    (if (seq parents)
      (update-in m (vec (reverse parents)) dissoc k)
      (dissoc m k))))

(defn- store-dissoc
  [_ctx store path]
  (swap! store dissoc-in path))

(defn- console-log
  [_ctx _store & xs]
  #?(:cljs (apply js/console.log (map clj->js xs))
     :clj (apply println xs)))

(defn- get-json
  [{:keys [dispatch]} _store url action-k]
  #?(:cljs (-> (js/fetch url #js {:headers #js {"Accept" "application/json"}})
               (.then (fn [response]
                        (if (.-ok response)
                          (.json response)
                          (throw (ex-info (str "GET " url " -> " (.-status response)) {:status (.-status response)})))))
               (.then (fn [data] (dispatch [[action-k (js->clj data :keywordize-keys true)]])))
               (.catch (fn [error] (dispatch [[action-k nil (ex-message error)]]))))
     :clj (dispatch [[action-k nil (str "GET " url ": fetch runs in the browser")]])))

(def standard-effects
  {:store/assoc-in store-assoc-in
   :store/dissoc store-dissoc
   :http/get-json get-json
   :log/console console-log})

(defn- event-target-value
  [{:replicant/keys [dom-event]}]
  #?(:cljs (some-> dom-event .-target .-value)
     :clj (-> dom-event :target :value)))

(defn- prevent-default
  "Stops the browser's own handling of the event (a form's submit reloading the page); nothing in the JVM."
  #?(:cljs [dispatch-data] :clj [_dispatch-data])
  #?(:cljs (some-> (:replicant/dom-event dispatch-data) .preventDefault))
  nil)

(def standard-placeholders
  {:event.target/value event-target-value
   :event/prevent-default prevent-default})

(defn nexus
  [{:keys [actions effects placeholders]}]
  {:nexus/system->state deref
   :nexus/actions actions
   :nexus/effects (merge standard-effects effects)
   :nexus/placeholders (merge standard-placeholders placeholders)})

(defn dispatch!
  [nexus store dispatch-data actions]
  (nexus/dispatch nexus store dispatch-data actions))

#?(:cljs
   (defn mount!
     [{:keys [store nexus view root]}]
     (let [render (fn [state] (r/render root (view state)))]
       (r/set-dispatch! (fn [dispatch-data actions] (dispatch! nexus store dispatch-data actions)))
       (remove-watch store ::render)
       (add-watch store ::render (fn [_ _ _ state] (render state)))
       (render @store))))
