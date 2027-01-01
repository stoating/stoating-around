(ns stoating.http.core
  (:require [cheshire.core :as cheshire]
            [clojure.java.io :as io]
            [reitit.ring :as ring]
            [ring.adapter.jetty :as jetty]
            [ring.util.response :as response]))

(def security-headers
  "Sent with every response: no sniffing, no framing, no referrer beyond the origin."
  {"X-Content-Type-Options" "nosniff"
   "X-Frame-Options" "DENY"
   "Referrer-Policy" "strict-origin-when-cross-origin"})

(defn json
  [status body]
  {:status status
   :headers {"Content-Type" "application/json; charset=utf-8"}
   :body (cheshire/generate-string body)})

(defn- with-headers
  [headers response]
  (when response
    (update response :headers (partial merge headers))))

(defn- wrap-headers
  [handler headers]
  (fn [request]
    (with-headers headers (handler request))))

(defn- spa-index-handler
  "index.html for any GET no route or file answered: the single-page app routes it."
  [spa-index]
  (fn [{:keys [request-method]}]
    (when (and spa-index (= :get request-method) (io/resource spa-index))
      (-> (response/resource-response spa-index)
          (response/content-type "text/html; charset=utf-8")))))

(defn- not-found
  [_]
  (json 404 {:error "not found"}))

(defn handler
  [routes {:keys [static-root spa-index headers]}]
  (-> (ring/ring-handler
       (ring/router routes)
       (ring/routes
        (if static-root
          (ring/create-resource-handler {:path "/" :root static-root})
          (constantly nil))
        (spa-index-handler spa-index)
        not-found))
      (wrap-headers (merge security-headers headers))))

(defn start-server
  [handler {:keys [port host] :or {host "127.0.0.1"}}]
  (jetty/run-jetty handler {:port port :host host :join? false}))

(defn stop-server
  [server]
  (.stop ^org.eclipse.jetty.server.Server server))
