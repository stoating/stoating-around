(ns stoating.http.interface
  "HTTP for any app: a Ring handler from reitit route data, with security headers, JSON responses, static files
   from the classpath and, for a single-page app, index.html for every other GET; and Jetty to serve it. An app
   brings its routes; nothing here knows what they mean.

   (def handler (http/handler [[\"/api/ping\" {:get (fn [_] (http/json 200 {:pong true}))}]]
                              {:static-root \"public\" :spa-index \"public/index.html\"}))
   (def server (http/start-server handler {:port 3010}))
   (http/stop-server server)"
  (:require [stoating.http.core :as core]))

(defn handler
  "A Ring handler for reitit `routes`. `opts`: :static-root (a classpath folder served as files, e.g. \"public\"),
   :spa-index (a classpath file answered for any other GET: a single-page app's index.html), :headers (more
   response headers, over the security defaults)."
  [routes opts]
  (core/handler routes opts))

(defn json
  "A JSON response: `status` and `body` (data)."
  [status body]
  (core/json status body))

(defn start-server
  "Serves `handler` with Jetty on `opts`' :port (and :host, default 127.0.0.1: nginx in front); the server."
  [handler opts]
  (core/start-server handler opts))

(defn stop-server
  "Stops `server`."
  [server]
  (core/stop-server server))
