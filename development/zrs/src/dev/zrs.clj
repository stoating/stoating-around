(ns dev.zrs
  "zacharyrslade.com in the REPL: a dev server rendering each page and the stylesheet on every request, so a change
   (re-evaluated, or saved and reloaded) shows on the next browser refresh. Production has no server: bb build:zrs
   writes the same pages as files."
  (:require [stoating.http.interface :as http]
            [stoating.zrs-site.build :as build]
            [stoating.zrs-site.content :as content]))

(def port 3020)

(defonce ^{:doc "The running server, or nil."} server nil)

(defn- html
  [text]
  {:status 200 :headers {"Content-Type" "text/html; charset=utf-8"} :body text})

(defn routes
  "Each language's page and /app.css, rendered per request (through the vars, so re-evaluated code shows)."
  []
  (conj (mapv (fn [{:keys [lang path]}] [path {:get (fn [_] (html (build/page-html lang)))}])
              content/languages)
        ["/app.css" {:get (fn [_] {:status 200
                                   :headers {"Content-Type" "text/css; charset=utf-8"}
                                   :body (build/css)})}]))

(defn start!
  []
  (when-not server
    (alter-var-root #'server (constantly (http/start-server (http/handler (routes) {}) {:port port})))
    (println (str "zacharyrslade on http://localhost:" port)))
  :started)

(defn stop!
  []
  (when server
    (http/stop-server server)
    (alter-var-root #'server (constantly nil)))
  :stopped)

(defn restart!
  []
  (stop!)
  (start!))
