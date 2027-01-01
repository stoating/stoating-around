(ns stoating.config.interface
  "Reads an app's Aero config (https://github.com/juxt/aero) for a profile: #profile, #env, #or, #ref and the rest
   of Aero's tags, plus #secret, which wraps a value so it never prints (stoating.secret). A config is plain data:
   nothing here knows what an app's keys mean.

   (config/read-config (io/resource \"stoating/config.edn\") {:profile :dev})"
  (:require [stoating.config.core :as core]))

(defn read-config
  "The config at `source` (a resource, file or path) for `opts`' :profile (:dev, :test, :prod ...). `opts` is
   Aero's: :profile, :resolver."
  [source opts]
  (core/read-config source opts))
