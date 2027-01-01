(ns stoating.config.core
  (:require [aero.core :as aero]
            [stoating.secret.interface :as secret]))

(defmethod aero/reader 'secret
  [_opts _tag value]
  (secret/wrap value))

(defn read-config
  [source opts]
  (aero/read-config source opts))
