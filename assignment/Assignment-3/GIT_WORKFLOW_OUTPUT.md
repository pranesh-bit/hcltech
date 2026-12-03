# Assignment 3 — Git Branching, Merge Conflict Resolution & Remote Workflow Evidence

Repository URL (GitHub): https://github.com/pranesh-bit/hcltech/tree/main/assignment/Assignment-3

---

## 1. Initialize Repository & Add README + `.gitignore`

```text
$ git init -b main
Initialized empty Git repository in .../student-record-app/.git/

$ git add .
$ git commit -m "chore: initialize student record repo with README and Maven .gitignore"
[main (root-commit) ff9dced] chore: initialize student record repo with README and Maven .gitignore
 4 files changed, 120 insertions(+)
 create mode 100644 .gitignore
 create mode 100644 README.md
 create mode 100644 src/main/java/assignment3/Student.java
 create mode 100644 src/main/java/assignment3/StudentRecordService.java
```

---

## 2. Feature Branch Workflow (`feature/search-and-update`)

```text
$ git checkout -b feature/search-and-update
Switched to a new branch 'feature/search-and-update'

# Implemented findById(int), findByDepartment(String), and updateMarks(int, int)
$ git add src/main/java/assignment3/StudentRecordService.java
$ git commit -m "feat: add student lookup by ID/department and marks update"
[feature/search-and-update 39a415f] feat: add student lookup by ID/department and marks update
 1 file changed, 25 insertions(+), 1 deletion(-)

$ git checkout main
$ git merge --no-ff feature/search-and-update -m "merge: integrate feature/search-and-update into main"
Merge made by the 'ort' strategy.
 src/main/java/assignment3/StudentRecordService.java | 26 +++++++++++++++++++++++++-
 1 file changed, 25 insertions(+), 1 deletion(-)
```

---

## 3. Deliberate Merge Conflict & Resolution

Two branches (`feature/pass-threshold` and `feature/honors-classification`) both branched from `main` and modified the exact same `evaluateStanding(Student)` method in `StudentRecordService.java`.

### Branch A (`feature/pass-threshold`)
```text
$ git checkout -b feature/pass-threshold
$ git commit -am "feat: implement pass/fail threshold standing rule"
[feature/pass-threshold 9233cc1] feat: implement pass/fail threshold standing rule
 1 file changed, 2 insertions(+), 2 deletions(-)
```

### Branch B (`feature/honors-classification`)
```text
$ git checkout main
$ git checkout -b feature/honors-classification
$ git commit -am "feat: implement distinction/merit standing rule"
[feature/honors-classification 966b80f] feat: implement distinction/merit standing rule
 1 file changed, 4 insertions(+), 2 deletions(-)
```

### Merging Both into `main` (Triggering Conflict)
```text
$ git checkout main
$ git merge --no-ff feature/pass-threshold -m "merge: apply pass threshold rule"
Merge made by the 'ort' strategy.
 src/main/java/assignment3/StudentRecordService.java | 4 ++--
 1 file changed, 2 insertions(+), 2 deletions(-)

$ git merge feature/honors-classification
Auto-merging src/main/java/assignment3/StudentRecordService.java
CONFLICT (content): Merge conflict in src/main/java/assignment3/StudentRecordService.java
Automatic merge failed; fix conflicts and then commit the result.

$ git status -s
UU src/main/java/assignment3/StudentRecordService.java
```

### Conflict Markers Observed in `StudentRecordService.java`
```java
    public String evaluateStanding(Student student) {
<<<<<<< HEAD
        // Pass/Fail threshold rule (Branch A)
        return student.getMarks() >= 50 ? "PASS" : "FAIL";
=======
        // Honors classification rule (Branch B)
        if (student.getMarks() >= 85) return "DISTINCTION";
        if (student.getMarks() >= 65) return "MERIT";
        return "STANDARD";
>>>>>>> feature/honors-classification
    }
```

### How It Was Resolved
1. Opened `StudentRecordService.java` and reviewed both conflicting blocks.
2. Kept the honors tiers (`DISTINCTION >= 85`, `MERIT >= 65`) from `feature/honors-classification` AND preserved the `PASS` (`>= 50`) / `FAIL` (`< 50`) boundary from `feature/pass-threshold` instead of `"STANDARD"`.
3. Removed all conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`), staged the resolved file, and committed the merge:

```text
$ git add src/main/java/assignment3/StudentRecordService.java
$ git commit -m "merge: resolve conflict combining honors tiers with pass/fail threshold"
[main aac75f4] merge: resolve conflict combining honors tiers with pass/fail threshold
```

---

## 4. Remote Repository Push & Pull Demonstration

```text
# Connect local repo to bare remote and push main
$ git remote add origin .../remote-origin.git
$ git push -u origin main
To .../remote-origin.git
 * [new branch]      main -> main
branch 'main' set up to track 'origin/main'.

# Collaborator clones origin, adds StudentData.java, and pushes
$ git clone .../remote-origin.git collaborator-clone
$ git add src/main/java/assignment3/StudentData.java
$ git commit -m "feat: add sample student dataset from collaborator"
[main e140a20] feat: add sample student dataset from collaborator
$ git push origin main
To .../remote-origin.git
   aac75f4..e140a20  main -> main

# Original local repo pulls the remote collaborator commit
$ git pull origin main
From .../remote-origin
 * branch            main       -> FETCH_HEAD
   aac75f4..e140a20  main       -> origin/main
Updating aac75f4..e140a20
Fast-forward
 src/main/java/assignment3/StudentData.java | 23 +++++++++++++++++++++++
 1 file changed, 23 insertions(+)
 create mode 100644 src/main/java/assignment3/StudentData.java
```

---

## 5. Commit History & Branch Graph

```text
$ git log --graph --oneline --all --decorate
* e140a20 (HEAD -> main, origin/main) feat: add sample student dataset from collaborator
*   aac75f4 merge: resolve conflict combining honors tiers with pass/fail threshold
|\
| * 966b80f (feature/honors-classification) feat: implement distinction/merit standing rule
* |   25f5c51 merge: apply pass threshold rule
|\ \
| |/
|/|
| * 9233cc1 (feature/pass-threshold) feat: implement pass/fail threshold standing rule
|/
*   8521593 merge: integrate feature/search-and-update into main
|\
| * 39a415f (feature/search-and-update) feat: add student lookup by ID/department and marks update
|/
* ff9dced chore: initialize student record repo with README and Maven .gitignore

$ git branch -a
  feature/honors-classification
  feature/pass-threshold
  feature/search-and-update
* main
  remotes/origin/main
```
