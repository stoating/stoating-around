(ns stoating.stoating-frontend.core
  "The browser app's entry point: `init` once on load, `reload!` after every hot reload (shadow-cljs keeps the
   store, so the state survives a code change)."
  (:require [stoating.dispatch.interface :as dispatch]
            [stoating.stoating-frontend.actions :as actions]
            [stoating.stoating-frontend.views :as views]))

(defonce store
  (atom {:counter 0}))

(defn- mount!
  []
  (dispatch/mount! {:store store
                    :nexus (dispatch/nexus {:actions actions/actions})
                    :view views/app
                    :root (js/document.getElementById "app")}))

(defn ^:dev/after-load reload!
  []
  (mount!))

(defn init
  []
  (mount!))
