# Assignment 3 — Git Fundamentals and Collaboration (Java 17)

## Objectives
1. Create a Git repository for a Student Record Application and add a `README.md` file.
2. Create a feature branch, implement a small feature (`findById`, `findByDepartment`, `updateMarks`), commit the changes, and merge into `main`.
3. Create a deliberate merge conflict using two branches (`feature/pass-threshold` and `feature/honors-classification`) and document how it was resolved.
4. Prepare a `.gitignore` suitable for a Java/Maven project.
5. Connect to a remote repository and demonstrate `git push` and `git pull` operations.

## Project Structure
```text
Assignment-3/
├── .gitignore
├── pom.xml
├── README.md
├── ONE-PAGE-EXPLANATION.md
├── GIT_WORKFLOW_OUTPUT.md
├── sample-output.txt
└── src/
    ├── main/java/assignment3/
    │   ├── Student.java
    │   ├── StudentData.java
    │   ├── StudentRecordService.java
    │   └── Assignment3App.java
    └── test/java/assignment3/
        └── Assignment3Test.java
```

## Git Workflow Summary
1. **Init & Baseline (`ff9dced`):** `git init -b main`, added `README.md`, Java/Maven `.gitignore`, `Student.java`, and `StudentRecordService.java`.
2. **Feature Branch (`39a415f` -> `8521593`):** Created `feature/search-and-update`, added `findById()`, `findByDepartment()`, and `updateMarks()`, and merged into `main`.
3. **Deliberate Conflict & Resolution (`aac75f4`):** Merged `feature/pass-threshold` (`9233cc1`) then `feature/honors-classification` (`966b80f`), resolved the conflict in `StudentRecordService.evaluateStanding()` combining `DISTINCTION`, `MERIT`, `PASS`, and `FAIL`, and committed.
4. **Remote Push & Pull (`e140a20`):** Pushed `main` to `origin`, pulled collaborator commit `StudentData.java`, and pushed to GitHub (`https://github.com/pranesh-bit/hcltech`).

Full terminal outputs, conflict markers, and commit graph are documented in [`GIT_WORKFLOW_OUTPUT.md`](./GIT_WORKFLOW_OUTPUT.md).

## How to Build, Test, and Run
```bash
mvn clean test
mvn package
java -jar target/assignment-3-git-fundamentals-1.0.0.jar
```

## Sample Output
```text
=== Assignment 3: Student Record Application ===
Total Students Registered: 6

All Student Records & Academic Standing:
ID: 101 | Name: Aarav Sharma   | Dept: CSE | Marks:  92 | Standing: DISTINCTION
ID: 102 | Name: Diya Nair      | Dept: ECE | Marks:  76 | Standing: MERIT
ID: 103 | Name: Rohan Verma    | Dept: CSE | Marks:  58 | Standing: PASS
ID: 104 | Name: Sneha Iyer     | Dept: IT  | Marks:  42 | Standing: FAIL
ID: 105 | Name: Karthik Reddy  | Dept: ECE | Marks:  88 | Standing: DISTINCTION
ID: 106 | Name: Meera Joshi    | Dept: IT  | Marks:  64 | Standing: PASS

Feature Branch Demo - Lookup ID 102:
Found: Student{id=102, name='Diya Nair', department='ECE', marks=76}

Feature Branch Demo - CSE Department Filter:
Student{id=101, name='Aarav Sharma', department='CSE', marks=92}
Student{id=103, name='Rohan Verma', department='CSE', marks=58}

Feature Branch Demo - Update Marks for ID 106 (64 -> 72):
Updated: Student{id=106, name='Meera Joshi', department='IT', marks=72} | New Standing: MERIT
```
