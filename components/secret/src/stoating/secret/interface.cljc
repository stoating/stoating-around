(ns stoating.secret.interface
  "A value that never shows itself: printed, logged, tapped or put in an exception, it reads <redacted>. Only
   `reveal` gives the value back, at the one place that needs it (an HTTP header, a password check).

   (def token (secret/wrap \"abc123\"))
   (str token)            ;=> \"<redacted>\"
   (secret/reveal token)  ;=> \"abc123\""
  (:require [stoating.secret.core :as core]))

(defn wrap
  "`value` as a secret. A secret stays itself."
  [value]
  (core/wrap value))

(defn reveal
  "The value a secret holds; anything else as it is."
  [x]
  (core/reveal x))

(defn secret?
  "Whether `x` is a secret."
  [x]
  (core/secret? x))
