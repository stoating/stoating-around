(ns stoating.zrs-site.content
  "zacharyrslade.com's content, as data. Text that differs per language is {:en \"...\" :de \"...\"}; `localize`
   gives the data for one language. Ported from the old site (src/data/*.tsx). `; draft:` marks a change made in the
   port, with the old text, for Zack to keep or undo."
  (:require [clojure.string :as str]
            [clojure.walk :as walk]))

(def languages
  "Each language's path prefix and name, in the order the switcher shows them."
  [{:lang :en :path "/" :label "English"}
   {:lang :de :path "/de/" :label "Deutsch"}])

(def site
  {:title "Zachary Slade"
   :description {:en "Welcome to my personal page"
                 :de "Willkommen auf meiner persönlichen Seite"} ; draft: was English only
   :url "https://zacharyrslade.com"})

(def nav
  [{:id "hero" :label {:en "Home" :de "Start"} :wide-only? true} ; draft: de was "Heim"
   {:id "about" :label {:en "About" :de "Über mich"}}
   {:id "resume" :label {:en "Resume" :de "CV"}}
   {:id "stoating" :label {:en "Stoating" :de "Stoating"}}
   {:id "contact" :label {:en "Contact" :de "Kontakt"} :wide-only? true}])

(def email
  "zack.slade@gmail.com")

(def links
  "Each link, and where it shows: :hero (the hero's icons), :profiles (résumé, contact and footer)."
  [{:id :linkedin :label "LinkedIn" :href "https://www.linkedin.com/in/zacharyslade1" :icon :linkedin
    :shows #{:hero :profiles}}
   {:id :xing :label "Xing" :href "https://www.xing.com/profile/Zachary_Slade" :icon :xing
    :shows #{:hero :profiles}}
   {:id :github :label "GitHub" :href "https://github.com/stoating" :icon :github
    :shows #{:hero :profiles}}
   ;; The old site linked hand-made PDFs (public/documents); these are printed from this page at build time.
   {:id :resume-en :label "Resume - EN" :href "/resume-en.pdf" :icon :file-pdf :shows #{:hero}}
   {:id :resume-de :label "Resume - DE" :href "/resume-de.pdf" :icon :file-pdf :shows #{:hero}}])

(def hero
  {:name "Zachary Slade"
   :text {:en "Lifelong learner. Chronically curious"
          :de "Lebenslang lernend. Chronisch neugierig"} ; draft: was "Etwas Witziges, damit ich eingestellt werde"
   :photo {:src "/images/zack-look-right-color-02.webp" :alt {:en "Zack, looking right" :de "Zack, nach rechts blickend"}}})

(def about
  {:title {:en "about me" :de "über mich"}
   :description
   {:en "My name is Zachary (but most people just call me Zack). I am a software engineer with a passion for learning
         and creating. My professional career has focused on embedded systems development but my technical interests
         span many areas of software development. I have experience in software project management, education, and
         hardware test systems scaling and design. In my free time I enjoy programming personal projects, camping,
         traveling and dabbling in art."
    ;; draft: grammar ("hat sich mit ... konzentriert, aber ... umfassen jedoch"; "im Software Projektmanagement")
    :de "Mein Name ist Zachary (aber die meisten Leute nennen mich einfach Zack). Ich bin Software-Ingenieur mit einer
         Leidenschaft für Lernen und Kreieren. Meine berufliche Laufbahn hat sich auf die Entwicklung von Embedded
         Systems konzentriert, aber meine technischen Interessen umfassen viele Bereiche der Softwareentwicklung. Ich
         habe Erfahrung im Software-Projektmanagement, in der Ausbildung sowie in Skalierung und Design von
         Hardware-Testsystemen. In meiner Freizeit programmiere ich gerne persönliche Projekte, gehe campen, reise und
         beschäftige mich mit Kunst."}
   :items [{:icon :bat-mask :title {:en "title" :de "titel"}
            :value {:en "Software Engineer" :de "Softwareentwickler"}}
           {:icon :flag-usa :title {:en "nationality" :de "nationalität"}
            :value {:en "American" :de "Amerikaner"}}
           {:icon :pin-drop :title {:en "location" :de "standort"}
            :value {:en "Stuttgart, Germany" :de "Stuttgart, Deutschland"}}
           {:icon :car :title {:en "employer" :de "arbeitgeber"}
            :value "Bosch Engineering GmbH"}]})

(def resume
  {:name "Zachary R. Slade"
   :photo {:src "/images/zack-resume-profile.webp" :alt {:en "Zack" :de "Zack"}}
   :summary {:en "A dedicated software engineer who takes pride in his work and finds joy in helping others. An
                  optimistic team player who is not afraid to tackle difficult problems and get the job done." ; draft: "teamplayer"
             :de "Ein engagierter Software-Ingenieur, der stolz auf seine Arbeit ist und Freude daran hat, anderen zu
                  helfen. Ein optimistischer Teamplayer, der sich nicht scheut, schwierige Probleme anzugehen und die
                  Arbeit zu erledigen."}
   :contact {:title {:en "Contact" :de "Kontakt"}
             :address {:en "Stuttgart, Germany" :de "Stuttgart, Deutschland"} ; draft: was English only
             :phone {:label {:en "Cell" :de "Handy"} :number "+49 172 189 3085"}
             :email email}
   :links-title "Links"
   :education {:title {:en "Education" :de "Ausbildung"} ; draft: was "Education" in both
               :school "Valparaiso University"
               :location "Valparaiso, Indiana"
               :scores "GPA: 3.53/4.00; GRE: 1360"
               :degree "B.S. Computer Engineering"
               :minors [{:en "Math Minor" :de "Nebenfach Mathematik"} ; draft: "Mathe"
                        {:en "Chinese Minor" :de "Nebenfach Chinesisch"}]
               :graduated {:en "December 2011" :de "Dezember 2011"}}
   :languages {:title {:en "Languages" :de "Sprachen"}
               :items [{:icon :pie-slice :name {:en "English" :de "Englisch"}
                        :level {:en "Native" :de "Muttersprache"}}
                       {:icon :pretzel :name {:en "German" :de "Deutsch"} :level "B1"}]}
   :interests {:title {:en "Interests" :de "Interessen"}
               :items [{:icon :campground :name {:en "Camping" :de "Zelten"}}
                       {:icon :globe-americas :name {:en "Traveling" :de "Reisen"}}
                       {:icon :palette :name {:en "Art" :de "Kunst"}}]}
   :experience
   {:title {:en "Experience" :de "Erfahrung"}
    :companies
    [{:company "Bosch Engineering GmbH"
      :positions
      [{:title {:en "Senior Automation Engineer - Active Safety"
                :de "Senior Automatisierungsingenieur - Active Safety"} ; draft: "Ingeniuer"
        :location {:en "Stuttgart, Germany" :de "Stuttgart, Deutschland"}
        :dates {:en "May 2022 - Present" :de "Mai 2022 - Heute"}
        :highlights
        [{:en "Complete project ownership from design to coding of a low-cost HIL for automated testing of active safety
               software"
          :de "Vollständige Projektverantwortung, vom Design bis zum Code, für ein kostengünstiges HIL zum automatisierten
               Testen von Active-Safety-Software"} ; draft: was "... eines kostenarm HIL für automatisierte Tests von active safety software"
         {:en "Coordinate with leadership to plan and prioritize DevOps activities with consideration for available
               resources and time"
          :de "Planung und Priorisierung von DevOps-Aktivitäten unter Berücksichtigung der verfügbaren Ressourcen und
               Zeit"}
         {:en "Manage students and coordinate with an international team to meet timing goals for various automation
               initiatives"
          :de "Koordination mit Praktikanten und einem internationalen Team zur Einhaltung von Zeitzielen für
               Automatisierungsthemen"}]}
       {:title "Software Project Component Manager - Chassis Systems"
        :location {:en "Stuttgart, Germany" :de "Stuttgart, Deutschland"}
        :dates {:en "November 2017 - May 2022" :de "November 2017 - Mai 2022"}
        :highlights
        [{:en "Software Project Component Manager for the largest, most profitable radar project and team in the Bosch
               Engineering Group"
          :de "Software Project Component Manager für das größte und profitabelste Radarprojekt bei der Bosch
               Engineering GmbH"}
         {:en "Primary customer contact for technical analysis and change requests to my project's code base" ; draft: "projects"
          :de "Hauptansprechpartner des Kunden für technische Analysen und Änderungswünsche an der Codebasis meines
               Projekts"}
         {:en "Perform detailed project planning, requirements analysis, technical implementation, testing strategy, and
               numerous supporting tasks across multiple parts of the code base for an international, diverse team of
               engineers"
          :de "Durchführung von detaillierter Projektplanung, Anforderungsanalyse, technischer Implementierung,
               Teststrategie und diversen unterstützenden Aufgaben in mehreren Teilen der Codebasis für ein
               internationales, vielfältiges Ingenieurteam"}]}]}
     {:company "White Tie Games LLC"
      :positions
      [{:title {:en "Co-Founder" :de "Mitgründer"}
        :location {:en "Akron, OH, USA" :de "Akron, OH, Vereinigte Staaten"}
        :dates {:en "August 2015 - July 2017" :de "August 2015 - Juli 2017"}
        :highlights
        [{:en "Design, build and manage an online marketplace selling PC videogames using an affiliate program with
               online personalities"
          :de "Design, Aufbau und Verwaltung eines Online-Marketplace für PC-Videospiele unter Verwendung eines
               Partnerprogramms mit Online-Personalities"}
         {:en "Full-Stack web development using the Laravel MVC Framework incl. SQL database design, PHP, HTML, CSS, and
               Javascript"
          :de "Full-Stack-Webentwicklung mit dem Laravel MVC Framework inkl. SQL-Datenbankdesign, PHP, HTML, CSS und
               Javascript"}
         {:en "Developed website design skills, UX, art asset development, IT, and Amazon Web Services (AWS) including
               EC2 servers and S3"
          :de "Entwickelte Fähigkeiten in den Bereichen Website-Design, UX, Entwicklung von Grafiken, IT und Amazon Web
               Services (AWS)"}
         {:en "Account management and team management for building art assets and managing affiliate accounts"
          :de "Account-Management und Team-Management für den Aufbau von Grafiken und die Verwaltung von
               Partner-Accounts"}]}]}
     {:company "Bosch Engineering Group"
      :positions
      [{:title {:en "Engineering Chassis Software Engineer" :de "Engineering Chassis Softwareingenieur"}
        :location {:en "Farmington Hills, MI, USA" :de "Farmington Hills, MI, Vereinigte Staaten"}
        :dates {:en "January 2014 - January 2017" :de "Januar 2014 - Januar 2017"}
        :highlights
        [{:en "Performed my role as Complete Software Project Responsible and oversaw the timely release of multiple
               projects yearly"
          :de "Gesamt-Softwareprojekt Verantwortlich. Überwachte die rechtzeitige Freigabe von mehreren Projekten pro
               Jahr"}
         {:en "Led small teams and coordinated with other software groups to ensure successful project releases"
          :de "Leitete kleine Teams und koordinierte mit anderen Softwaregruppen, um erfolgreiche Projektfreigaben zu
               gewährleisten"}
         {:en "Acted as Diagnostic Communication and Diagnostic Software Responsible for all departmental programs"
          :de "Verantwortlich für die Diagnosekommunikation und die Diagnosesoftware für alle Programme der Abteilung"}]}]}
     ;; The old site's order and dates, kept: they overlap (the MES and sales positions share their dates). To check.
     {:company "Robert Bosch LLC"
      :positions
      [{:title {:en "Complete Software Project Responsible" :de "Gesamt-Softwareprojekt Verantwortlich"}
        :location {:en "Farmington Hills, MI, USA" :de "Farmington Hills, MI, Vereinigte Staaten"}
        :dates {:en "February 2012 - August 2012" :de "Februar 2012 - August 2012"}
        :highlights
        [{:en "Successfully developed customer logic, network communication, diagnostics, and software integrations for
               electronic steering control systems"
          :de "Entwicklung von Kundenlogik, Netzwerkkommunikation, Diagnose und Software-Integrationen für
               elektronische Lenkungssysteme"} ; draft: "Net-Kommunikation"
         {:en "Produced safety critical automotive software in a large group under strict time constraints"
          :de "Erstellung von sicherheitskritischer Software für Kraftfahrzeuge in einer großen Gruppe unter strengen
               Zeitvorgaben"}]}
       {:title {:en "Manufacturing Execution Systems (MES) Engineer" :de "Manufacturing Execution Systems (MES) Ingenieur"}
        :location {:en "Anderson, SC, USA" :de "Anderson, SC, Vereinigte Staaten"}
        :dates {:en "August 2012 - February 2013" :de "August 2012 - Februar 2013"}
        :highlights
        [{:en "Built SQL databases, data acquisition programs and HTML webpages for the Planar Sensor Element
               manufacturing line"
          :de "Erstellung von SQL-Datenbanken, Datenerfassungsprogrammen und HTML-Webseiten für die Planar Sensor
               Element (PSE) Fertigungslinie"} ; draft: "für das ... Fertigungslinie"
         {:en "Reduced failed move ticket transaction time for the PSE by 39%"
          :de "Reduzierung der Transaktionszeit für fehlgeschlagene Transfers bei der PSE um 39 %"}]}
       {:title {:en "Automotive Radar Systems Software Engineer" :de "Automotive Radar Systems Softwareingenieur"} ; draft: "Sofware"
        :location {:en "Abstatt, Germany" :de "Abstatt, Deutschland"}
        :dates {:en "February 2013 - August 2013" :de "Februar 2013 - August 2013"}
        :highlights
        [{:en "Developed radar software for the Porsche Cajun, Porsche E2 II, and VW PQx"
          :de "Entwicklung von Radarsoftware für den Porsche Cajun, Porsche E2 II und VW PQx"}
         {:en "Dramatically reduced endurance test sorting procedure from an overnight process to under 2 hours"
          :de "Dramatische Reduzierung des Sortierverfahrens für Dauertests von einer Nacht auf weniger als 2 Stunden"}]}
       {:title {:en "Automotive Engineering Sales Associate" :de "Automotive Engineering Vertriebsmitarbeiter"}
        :location {:en "Farmington Hills, MI, USA" :de "Farmington Hills, MI, Vereinigte Staaten"}
        :dates {:en "August 2012 - February 2013" :de "August 2012 - Februar 2013"}
        :highlights
        [{:en "Created websites, advertisements, and images for Bosch central and head up displays"
          :de "Erstellung von Websites, Werbungen und Bildern für Bosch Central und Head-up-Displays"}
         {:en "Accurately predicted Model Year 2014 Silverado base trim radio take rate within 0.5%"
          :de "Genaue Vorhersage der Abnahmerate der Silverado-Basisausstattung für das Modelljahr 2014 mit einer
               Genauigkeit von 0,5 %"} ; draft: "0,5" (no %)
         {:en "Led a project to create a fully traceable, streamlined flash and deliver process for development central
               displays"
          :de "Leitung eines Projekts zur Schaffung eines vollständig rückverfolgbaren, schlanken Flash- und
               Lieferprozesses für Central Displays"}]}]}]} ; draft: "rückverfolgbaren, Flash und Lieferprozesses"
   ;; draft question: the skills are 2022's; Clojure, Nix and the rest of this site's stack aren't in them yet.
   :skills
   {:title {:en "Skills" :de "Fähigkeiten"}
    :groups [{:name {:en "Project Management" :de "Projektmanagement"}
              :skills [{:name "Jira" :level 5} {:name "Confluence" :level 3} {:name "Bitbucket" :level 4}]}
             {:name {:en "Software Tools and Methods" :de "Software-Tools und Methoden"}
              :skills [{:name "SCM - IBM Rational Team Concert" :level 5} {:name "SCM - Git" :level 3}
                       {:name {:en "Method - Agile" :de "Methode - Agile"} :level 4}]}
             {:name {:en "Software Development" :de "Softwareentwicklung"}
              :skills [{:name "Python" :level 4} {:name "C" :level 3} {:name "Clojure" :level 2}]}
             {:name {:en "Platform Development" :de "Plattformentwicklung"}
              :skills [{:name "Jenkins" :level 5} {:name "JFrog Artifactory" :level 2}
                       {:name "Amazon Web Services" :level 2}]}]
    :max-level 5}})

(def stoating
  {:link {:href "https://stoating.com"
          ;; draft: was "Visit my Clojure blog and workspace at stoating.com" (English only); stoating.com has no blog
          :label {:en "Visit my Clojure workspace at stoating.com"
                  :de "Mein Clojure-Arbeitsplatz: stoating.com"}}
   ;; The animals that roam the section: the image, its drawn size (px, before :scale), and how far past each edge
   ;; it may go before it turns (the pictures have empty margins), as the old site had them.
   :critters [{:id "badger" :src "/images/stoating-badger.png" :width 920 :height 400 :scale 0.5
               :edges {:left -300 :right -100 :top 0 :bottom 0}}
              {:id "ferret" :src "/images/stoating-ferret.png" :width 920 :height 400 :scale 0.5
               :edges {:left -200 :right -180 :top 0 :bottom 0}}
              {:id "stoat-top-hat" :src "/images/stoating-stoat-top-hat.png" :width 640 :height 350 :scale 0.6
               :edges {:left -50 :right -60 :top 0 :bottom 0}}
              {:id "stoat" :src "/images/stoating-stoat.png" :width 350 :height 350 :scale 0.75
               :edges {:left -20 :right 0 :top 0 :bottom 0}}
              {:id "weasel" :src "/images/stoating-weasel.png" :width 920 :height 400 :scale 0.5
               :edges {:left -200 :right -100 :top 0 :bottom 0}}]})

(def contact
  ;; The old site had a form here (mailed through Vercel); a static site has none: email and profiles instead.
  {:title {:en "Reach Out" :de "Kontaktiere mich"}
   :email-label "Email"})

(def footer
  {:photo {:src "/images/zack-look-down-bw-02.webp" :alt {:en "Zack, looking down" :de "Zack, nach unten blickend"}}
   :signature {:src "/images/signature-white-black-fade-01.webp" :alt {:en "Signature" :de "Unterschrift"}}
   :credits {:en "Icons: Font Awesome (CC BY 4.0), game-icons.net by Lorc and Delapouite (CC BY 3.0), Material
                  Design (Apache 2.0)."
             :de "Icons: Font Awesome (CC BY 4.0), game-icons.net von Lorc und Delapouite (CC BY 3.0), Material
                  Design (Apache 2.0)."}})

(defn- translations?
  [x]
  (and (map? x) (contains? x :en) (every? #{:en :de} (keys x))))

(defn- squeeze
  "A text's line breaks and indentation (from wrapping it here) as single spaces."
  [x]
  (if (string? x) (str/replace x #"\s*\n\s*" " ") x))

(defn localize
  "`data` for `lang`: each {:en .. :de ..} becomes its `lang` text (English when it has none)."
  [lang data]
  (walk/postwalk (fn [x] (squeeze (if (translations? x) (get x lang (:en x)) x))) data))

(defn page
  "Everything the page shows, for `lang`."
  [lang]
  (localize lang {:lang lang :site site :nav nav :email email :links links :hero hero :about about :resume resume
                  :stoating stoating :contact contact :footer footer}))
