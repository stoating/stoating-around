(ns hooks-test
  (:require [babashka.fs :as fs]
            [babashka.process :as p]
            [clojure.test :refer [deftest is testing]]
            [hooks]))

(deftest clojure-files
  (is (every? hooks/clojure-file? ["a.clj" "b/c.cljs" "d.cljc" "bb/e.bb" "deps.edn"]))
  (is (not-any? hooks/clojure-file? ["README.md" "devenv.nix" "a.clj.orig" "package.json"])))

(deftest plan
  (testing "staged Clojure files are formatted and linted; other files are left alone"
    (is (= {:lint ["a.clj" "deps.edn"] :format ["a.clj"] :refused []}
           (hooks/plan ["a.clj" "deps.edn" "README.md"] []))))
  (testing "a staged file with unstaged changes is refused, not formatted"
    (is (= {:lint ["a.clj" "b.cljs"] :format ["b.cljs"] :refused ["a.clj"]}
           (hooks/plan ["a.clj" "b.cljs"] ["a.clj" "c.clj"])))))

(deftest staged-and-unstaged-in-a-repository
  (let [dir (str (fs/create-temp-dir))
        git #(apply p/shell {:dir dir :out :string :err :string} "git" "-c" "user.name=t" "-c" "user.email=t@t" %&)]
    (try
      (git "init" "-q")
      (spit (fs/file dir "old.clj") "(ns old)")
      (spit (fs/file dir "gone.clj") "(ns gone)")
      (git "add" ".")
      (git "commit" "-q" "-m" "init")
      (spit (fs/file dir "new file.clj") "(ns new)")
      (spit (fs/file dir "old.clj") "(ns old) 1")
      (git "add" "new file.clj" "old.clj")
      (git "rm" "-q" "gone.clj")
      (spit (fs/file dir "old.clj") "(ns old) 2")
      (binding [hooks/*dir* dir]
        (is (= #{"new file.clj" "old.clj"} (set (hooks/staged-files))) "added and changed, not deleted; spaces kept")
        (is (= ["old.clj"] (hooks/unstaged-files))))
      (finally
        (fs/delete-tree dir)))))
