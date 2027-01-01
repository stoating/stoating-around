(ns dev.css
  "Live CSS in dev: change a stylesheet and the open page restyles, without a reload and without losing its state.

   Two ways in, both in this JVM (no process to start, nothing to compile):
   - saving a stylesheet's file: directory-watcher (https://github.com/gmethvin/directory-watcher) sees it, and
     its namespace (and those built on it) reload. Its content hashing is off: with it on, a save that renames a
     temporary file over the original (many editors' safe write) goes unseen;
   - evaluating a stylesheet's namespace or a def in it in the REPL (or with clojure-mcp): a watch on its vars sees
     the new value.

   Either way the CSS is rewritten to target/dev-css/app.css. shadow-cljs watches that folder (shadow-cljs.edn:
   :watch-dir) and tells the open page, which fetches /app.css again: the backend computes it on every request in
   dev (config :live-css?). dev.system starts and stops it with the backend."
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [stoating.stoating-backend.stylesheet :as stylesheet])
  (:import [io.methvin.watcher DirectoryChangeEvent DirectoryChangeEvent$EventType DirectoryChangeListener
            DirectoryWatcher]))

(def out-file
  "What shadow-cljs watches: its name matches the page's <link href=\"/app.css\">."
  "target/dev-css/app.css")

(def sources
  "The stylesheets' source folders, and the namespaces to reload after one of their files changes, in order (the
   changed one first, then those built on it)."
  [{:dir "components/styles/src"
    :reload '[stoating.styles.interface stoating.stoating-backend.stylesheet]}
   {:dir "bases/stoating-backend/src"
    :only #{'stoating.stoating-backend.stylesheet}
    :reload '[stoating.stoating-backend.stylesheet]}])

(def ^:private watched-namespaces
  '[stoating.styles.core stoating.styles.interface stoating.stoating-backend.stylesheet])

(defonce ^:private state (atom {:watcher nil :last-css nil}))

(defn write!
  "Writes the current CSS to out-file, when it changed; an error in the stylesheet is printed, not thrown."
  []
  (locking state
    (try
      (let [css (stylesheet/css)]
        (when (not= css (:last-css @state))
          (io/make-parents out-file)
          (spit out-file css)
          (swap! state assoc :last-css css)
          (println "css: updated /app.css")))
      (catch Throwable t
        (println "css: the stylesheet failed:" (ex-message t))))))

(defn- watch-vars!
  "A watch on every var of the stylesheets' namespaces (again after a reload, for new defs)."
  []
  (doseq [ns-sym watched-namespaces
          :when (find-ns ns-sym)
          v (vals (ns-interns ns-sym))]
    (add-watch v ::css (fn [_ _ _ _] (write!)))))

(defn- file->ns
  "The namespace a source file under `dir` defines, by Clojure's naming rules; nil for anything else (an editor's
   lock, backup or temporary file)."
  [dir path]
  (when (re-matches #"[A-Za-z0-9_]+\.cljc?" (str (.getFileName path)))
    (let [relative (str (.relativize (.toAbsolutePath (.toPath (io/file dir))) (.toAbsolutePath path)))
          base (str/replace relative #"\.cljc?$" "")]
      (-> base (str/replace "/" ".") (str/replace "\\" ".") (str/replace "_" "-") symbol))))

(defn- on-change
  [{:keys [dir only reload]} ^DirectoryChangeEvent event]
  (when-let [changed (and (#{DirectoryChangeEvent$EventType/CREATE DirectoryChangeEvent$EventType/MODIFY}
                           (.eventType event))
                          (file->ns dir (.path event)))]
    (when (or (nil? only) (only changed))
      (try
        (doseq [ns-sym (distinct (cons changed reload))]
          (require ns-sym :reload))
        (watch-vars!)
        (write!)
        (catch Throwable t
          (println "css: reloading" changed "failed:" (ex-message (or (ex-cause t) t))))))))

(defn- watch-dir
  "A started watcher of `source`'s folder."
  [{:keys [dir] :as source}]
  (doto (-> (DirectoryWatcher/builder)
            (.paths [(.toPath (io/file dir))])
            (.fileHashing false)
            (.listener (reify DirectoryChangeListener
                         (onEvent [_ event] (on-change source event))))
            (.build))
    (.watchAsync)))

(defn start!
  "Writes the CSS, then watches the stylesheets' files and vars."
  []
  (when-not (:watcher @state)
    (write!)
    (watch-vars!)
    (swap! state assoc :watcher (mapv watch-dir sources)))
  :watching)

(defn stop!
  []
  (run! #(.close ^DirectoryWatcher %) (:watcher @state))
  (doseq [ns-sym watched-namespaces
          :when (find-ns ns-sym)
          v (vals (ns-interns ns-sym))]
    (remove-watch v ::css))
  (swap! state assoc :watcher nil)
  :stopped)
