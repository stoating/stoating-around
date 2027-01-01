(ns stoating.dispatch.interface
  "What makes a single-page app go: one store (an atom of the app's state), actions as data (Nexus:
   https://github.com/cjohansen/nexus), and Replicant rendering the state on every change. An app brings its
   actions (pure: state and args in, actions out), its view (state in, hiccup out) and any effects of its own;
   the standard ones are here.

   (def nexus (dispatch/nexus {:actions {:counter/inc (fn [state] [[:store/assoc-in [:counter] (inc (:counter state 0))]])}}))
   (dispatch/dispatch! nexus store [[:counter/inc]])         ; anywhere: the REPL, a test, a timer
   (dispatch/mount! {:store store :nexus nexus :view view :root (js/document.getElementById \"app\")})

   Standard effects: [:store/assoc-in path value], [:store/dissoc path-to-key], [:http/get-json url action-k]
   (dispatches [action-k data], or [action-k nil error] when it fails), [:log/console & xs].
   Standard placeholders: [:event.target/value] (an input's value), [:event/prevent-default] (a form's submit)."
  (:require [stoating.dispatch.core :as core]))

(defn nexus
  "The Nexus config: `opts`' :actions and :effects (maps of keyword to function) and :placeholders, over the
   standard ones."
  [opts]
  (core/nexus opts))

(defn dispatch!
  "Runs `actions` against `store`; `dispatch-data` (optional) is what placeholders read, e.g. the DOM event."
  ([nexus store actions]
   (core/dispatch! nexus store nil actions))
  ([nexus store dispatch-data actions]
   (core/dispatch! nexus store dispatch-data actions)))

#?(:cljs
   (defn mount!
     "Renders `opts`' :view of the :store's state into :root, again on every change, and sends every DOM event's
      actions through the :nexus. Safe to call again after a hot reload: it replaces what it set up."
     [opts]
     (core/mount! opts)))
