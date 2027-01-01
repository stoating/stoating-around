(ns stoating.zrs-site.content
  "zacharyrslade.com's text, per language. A placeholder for now: Phase 5 ports the real content here, as data.")

(def languages
  "Each language's path prefix and name, in the order the switcher shows them."
  [{:lang :en :path "/" :label "English"}
   {:lang :de :path "/de/" :label "Deutsch"}])

(def content
  {:en {:title "Zachary R. Slade"
        :tagline "Software engineer."
        :about "This site is being rebuilt: static pages, generated from Clojure."
        :contact-label "Contact"}
   :de {:title "Zachary R. Slade"
        :tagline "Softwareentwickler."
        :about "Diese Seite wird neu gebaut: statische Seiten, aus Clojure erzeugt."
        :contact-label "Kontakt"}})

(defn text
  "The text of `lang` (falling back to English)."
  [lang]
  (merge (:en content) (get content lang)))
