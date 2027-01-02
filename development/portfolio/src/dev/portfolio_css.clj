(ns dev.portfolio-css
  "The stylesheet Portfolio's scenes use (/app.css there): stoating.styles' defaults and base rules, then each app's
   theme under a class on <html>, and zacharyrslade's own rules, which Portfolio's background menu switches (shadow-cljs.edn: :background/options).

   A shadow-cljs build hook on the :portfolio build. It writes the CSS on every compile, and while the build is
   watched (bb frontend) it also watches the stylesheets' folders with shadow's own file watcher: saving a stylesheet
   rewrites the CSS, shadow (the build's :watch-dir) tells Portfolio, and Portfolio swaps it into the open scene. No
   reload, and no other REPL needed."
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [shadow.cljs.devtools.server.fs-watch :as fs-watch]))

(def out-file "target/portfolio/public/app.css")

(def ^:private stylesheet-namespaces
  "In load order: each after those it builds on."
  '[stoating.styles.core stoating.styles.interface stoating.stoating-backend.stylesheet stoating.zrs-site.stylesheet])

(def ^:private watched-dirs
  "The folders of stylesheet-namespaces' files."
  ["components/styles/src" "bases/stoating-backend/src" "bases/zrs-site/src"])

(defonce ^:private state (atom {:watcher nil :last-css nil}))

(defn themes
  "Each app's theme, by the class that switches to it."
  []
  (let [theme #(deref (requiring-resolve %))]
    [["html.theme-stoating" (theme 'stoating.stoating-backend.stylesheet/theme)]
     ["html.theme-stoating-dark" (merge (theme 'stoating.stoating-backend.stylesheet/theme)
                                        (theme 'stoating.stoating-backend.stylesheet/dark-theme))]
     ["html.theme-zrs" (theme 'stoating.zrs-site.stylesheet/theme)]]))

(defn css
  []
  (let [styles (requiring-resolve 'stoating.styles.interface/css)
        theme-css (requiring-resolve 'stoating.styles.interface/theme-css)]
    ;; zacharyrslade's own rules too (its classes all start zrs-), for its sections' scenes.
    (str/join "\n" (cons (styles {:rules @(requiring-resolve 'stoating.zrs-site.stylesheet/rules)})
                         (for [[selector theme] (themes)]
                           (theme-css selector theme))))))

(defn write!
  "Reloads the stylesheets, then writes out-file when the CSS changed (or is missing); a failing stylesheet is
   printed, not thrown (the build goes on, the page keeps its CSS)."
  []
  (locking state
    (try
      (run! #(require % :reload) stylesheet-namespaces)
      (let [text (css)]
        (when (or (not= text (:last-css @state)) (not (.exists (io/file out-file))))
          (io/make-parents out-file)
          (spit out-file text)
          (swap! state assoc :last-css text)
          (println "portfolio css: updated /app.css")))
      (catch Throwable t
        (println "portfolio css: the stylesheet failed:" (ex-message (or (ex-cause t) t)))))))

(defn- watch!
  "Watches the stylesheets' folders, once per JVM."
  []
  (locking state
    (when-not (:watcher @state)
      (swap! state assoc :watcher
             (fs-watch/start {} (map io/file watched-dirs) ["clj" "cljc"] (fn [_changes] (write!)))))))

(defn hook
  {:shadow.build/stage :flush}
  [build-state]
  (write!)
  ;; :worker-info: the build is watched (bb frontend), not compiled once
  (when (:worker-info build-state)
    (watch!))
  build-state)
