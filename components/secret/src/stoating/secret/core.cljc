(ns stoating.secret.core
  "The secret type: its value is held, never printed.")

(def redacted
  "What a secret prints as."
  "<redacted>")

(deftype Secret [value]
  Object
  (toString [_] redacted)
  #?@(:cljs [IPrintWithWriter
             (-pr-writer [_ writer _] (-write writer redacted))]))

#?(:clj
   (defmethod print-method Secret [_ ^java.io.Writer writer]
     (.write writer ^String redacted)))

(defn secret?
  [x]
  (instance? Secret x))

(defn wrap
  [value]
  (if (secret? value)
    value
    (->Secret value)))

(defn reveal
  [x]
  (if (secret? x)
    (.-value ^Secret x)
    x))
