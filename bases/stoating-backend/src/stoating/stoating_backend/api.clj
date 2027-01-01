(ns stoating.stoating-backend.api
  "stoating's HTTP API: reitit route data, each handler a function of the request and the system's parts."
  (:require [stoating.db.interface :as db]
            [stoating.http.interface :as http]
            [stoating.stoating-backend.stylesheet :as stylesheet]))

(defn- counter-value
  [database id]
  (or (ffirst (db/q '[:find ?v :in $ ?id :where [?c :counter/id ?id] [?c :counter/value ?v]] database id))
      0))

(defn- count-visit!
  "Adds one to the :visits counter; its new value."
  [conn]
  (let [value (inc (counter-value (db/db conn) :visits))]
    (db/transact! conn [{:counter/id :visits :counter/value value}])
    value))

(defn- healthz
  [{:keys [conn]} _request]
  (http/json 200 {:ok true :basis-t (:t (db/db conn))}))

(defn- ping
  [{:keys [conn]} _request]
  (http/json 200 {:pong true :visits (count-visit! conn)}))

(defn- stylesheet
  [css _request]
  {:status 200
   :headers {"Content-Type" "text/css; charset=utf-8"}
   :body (css)})

(defn- css-source
  "/app.css's text as a function: computed once, or on every request with `live?` (dev: a changed stylesheet shows
   without a restart)."
  [live?]
  (if live?
    #(stylesheet/css)
    (constantly (stylesheet/css))))

(defn routes
  "The routes, given the system's parts (`deps`: :conn, and :live-css? in dev)."
  [{:keys [live-css?] :as deps}]
  (let [css (css-source live-css?)]
    [["/healthz" {:get (partial healthz deps)}]
     ["/app.css" {:get (partial stylesheet css)}]
     ["/api"
      ["/ping" {:get (partial ping deps)}]]]))
