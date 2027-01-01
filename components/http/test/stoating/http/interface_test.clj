(ns stoating.http.interface-test
  (:require [cheshire.core :as cheshire]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [stoating.http.interface :as http]))

(def ^:private handler
  (http/handler [["/api/ping" {:get (fn [_] (http/json 200 {:pong true}))}]]
                {:static-root "http-test/public" :spa-index "http-test/public/index.html"}))

(defn- body-text
  [{:keys [body]}]
  (if (string? body) body (slurp body)))

(deftest routes-files-and-the-spa
  (testing "a route answers JSON"
    (let [response (handler {:request-method :get :uri "/api/ping"})]
      (is (= 200 (:status response)))
      (is (= {"pong" true} (cheshire/parse-string (body-text response))))))
  (testing "a static file from the classpath"
    (is (= "body{}" (str/trim (body-text (handler {:request-method :get :uri "/app.css"}))))))
  (testing "any other GET: the single-page app's index.html"
    (let [response (handler {:request-method :get :uri "/some/client/route"})]
      (is (= 200 (:status response)))
      (is (str/includes? (body-text response) "test app"))))
  (testing "anything else: 404 in JSON"
    (is (= 404 (:status (handler {:request-method :post :uri "/nowhere"}))))))

(deftest security-headers-on-every-response
  (doseq [uri ["/api/ping" "/app.css" "/anything"]]
    (is (= "nosniff" (get-in (handler {:request-method :get :uri uri}) [:headers "X-Content-Type-Options"])) uri)))

(deftest serves-over-jetty
  (let [server (http/start-server handler {:port 0})
        port (-> server .getURI .getPort)]
    (try
      (is (= "{\"pong\":true}" (slurp (str "http://127.0.0.1:" port "/api/ping"))))
      (finally
        (http/stop-server server)))))
