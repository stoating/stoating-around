(ns ^:dev/always dev.portfolio
  "Portfolio's runner (https://github.com/cjohansen/portfolio): every brick's scenes (the *-scenes namespaces in its
   scenes/ folder, on deps.edn's :portfolio alias) at http://localhost:3030. bb frontend watches it beside the app.

   A scene's actions (a button's [[:counter/inc]]) go nowhere here: they show in Portfolio's taps panel and the
   browser console, so a scene shows what an element would dispatch."
  (:require [portfolio.ui :as ui]
            [replicant.dom :as r])
  (:require-macros [portfolio.runner]))

(r/set-dispatch!
 (fn [_ actions]
   (tap> actions)
   (js/console.log "actions:" (pr-str actions))))

(defn ^:export start
  []
  (ui/start! {:config (portfolio.runner/get-compiler-portfolio-config)}))

(start)
