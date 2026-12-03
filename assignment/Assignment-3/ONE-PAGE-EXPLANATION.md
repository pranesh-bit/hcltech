# One-Page Explanation — Assignment 3 (Git Fundamentals & Collaboration)

This assignment demonstrates end-to-end **Git version control and team collaboration** on a Java/Maven **Student Record Application**.

## 1. Repository Initialization & `.gitignore`
- Initialized a clean Git repository (`git init -b main`) with `README.md`, `Student.java`, and `StudentRecordService.java`.
- Added a Java/Maven `.gitignore` excluding build outputs (`target/`, `*.class`, `*.jar`, `*.war`), IDE metadata (`.idea/`, `*.iml`, `.vscode/`, `.settings/`), crash/log files (`*.log`, `hs_err_pid*`), and OS files (`.DS_Store`, `Thumbs.db`) so only source code and configuration are tracked.

## 2. Feature Branch Workflow
- Branched off `main` using `git checkout -b feature/search-and-update`.
- Implemented `findById()`, `findByDepartment()`, and immutable `updateMarks()`, committed atomically, and merged back into `main` using `--no-ff` to preserve feature history.

## 3. Deliberate Merge Conflict & Resolution
- Created two parallel branches from `main` — `feature/pass-threshold` and `feature/honors-classification` — that both edited `StudentRecordService.evaluateStanding(Student)`.
- Merged `feature/pass-threshold` cleanly first (`PASS >= 50 / FAIL < 50`), then merged `feature/honors-classification`, triggering a real `CONFLICT (content)` with `<<<<<<< HEAD`, `=======`, and `>>>>>>> feature/honors-classification` markers.
- Resolved the conflict by combining both rules (`DISTINCTION >= 85`, `MERIT >= 65`, `PASS >= 50`, `FAIL < 50`), staged with `git add`, and committed the resolution (`aac75f4`).

## 4. Remote Push & Pull Synchronization
- Connected the local repository (`git remote add origin ...`), pushed `main` with upstream tracking (`git push -u origin main`), simulated a collaborator pushing `StudentData.java` (`e140a20`), and synchronized back via `git pull origin main` (plus pushed the completed assignment to `https://github.com/pranesh-bit/hcltech`).
