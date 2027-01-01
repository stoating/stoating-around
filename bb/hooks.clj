(ns hooks
  "The git hooks (.githooks/, which devenv's shell sets as core.hooksPath; or bb hooks:install):

   - pre-commit: formats the staged Clojure files (cljfmt) and stages the result, then lints them (clj-kondo). Only
     what is staged is touched: a staged file that also has unstaged changes is refused, not formatted, since staging
     it again would commit those changes too.
   - pre-push: bb check and bb test, what CI would fail on.

   `git commit --no-verify` / `git push --no-verify` skip them."
  (:require [babashka.process :as p]
            [clojure.string :as str]))

(def ^:dynamic *dir*
  "Where git runs (nil: here)."
  nil)

(defn- git
  "git's output for `args`, or an exception with its error."
  [& args]
  (let [{:keys [exit out err]} (apply p/shell {:dir *dir* :out :string :err :string :continue true} "git" args)]
    (when-not (zero? exit)
      (throw (ex-info (str "git " (str/join " " args) ": " (str/trim err)) {:exit exit})))
    out))

(defn- nul-separated
  [text]
  (remove str/blank? (str/split text #"\u0000")))

(defn staged-files
  "The files the commit adds or changes (not deleted ones)."
  []
  (nul-separated (git "diff" "--cached" "--name-only" "--diff-filter=ACMR" "-z")))

(defn unstaged-files
  "The tracked files with changes not staged."
  []
  (nul-separated (git "diff" "--name-only" "-z")))

(defn clojure-file?
  "What cljfmt and clj-kondo read: Clojure, ClojureScript, cljc and babashka sources, and EDN."
  [path]
  (boolean (re-find #"\.(clj|cljs|cljc|bb|edn)$" path)))

(defn plan
  "From the staged and unstaged paths: :format, the staged Clojure files to format and stage again, and :refused,
   those that also have unstaged changes. cljfmt formats source files, not EDN (clj-kondo still lints it): :format
   has no .edn."
  [staged unstaged]
  (let [unstaged (set unstaged)
        clojure-files (filter clojure-file? staged)
        {refused true ok false} (group-by (comp boolean unstaged) clojure-files)]
    {:lint (vec clojure-files)
     :format (vec (remove #(str/ends-with? % ".edn") ok))
     :refused (vec refused)}))

(defn- fail!
  [& lines]
  (binding [*out* *err*]
    (run! println lines))
  (System/exit 1))

(defn- run-or-fail!
  [command message]
  (let [{:keys [exit]} @(p/process command {:inherit true})]
    (when-not (zero? exit)
      (fail! message))))

(defn pre-commit
  []
  (let [{:keys [lint format refused]} (plan (staged-files) (unstaged-files))]
    (when (seq refused)
      (apply fail! "pre-commit: these staged files also have unstaged changes; stage or stash them first, so the"
             "formatting can be staged without them:"
             (map #(str "  " %) refused)))
    (when (seq format)
      (run-or-fail! (into ["clojure" "-M:cljfmt" "fix"] format) "pre-commit: cljfmt failed.")
      (apply git "add" "--" format))
    (when (seq lint)
      (run-or-fail! (into ["clj-kondo" "--lint"] lint)
                    "pre-commit: clj-kondo found problems (above). Fix them, or commit with --no-verify."))))

(defn pre-push
  []
  (run-or-fail! ["bb" "check"] "pre-push: bb check failed (above). Push with --no-verify to skip.")
  (run-or-fail! ["bb" "test"] "pre-push: bb test failed (above). Push with --no-verify to skip."))

(defn install
  "Points git at .githooks/ (devenv's shell does this on entry)."
  []
  (git "config" "core.hooksPath" ".githooks")
  (println "git hooks: core.hooksPath is .githooks (pre-commit: format and lint; pre-push: check and test)"))
