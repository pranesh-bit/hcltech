# Assignment 8 — Backend Testing and Code Quality

Spring Boot 3.3.4 Student Grade & Record backend built to demonstrate JUnit 5 unit testing, boundary `@ParameterizedTest`, Mockito behavior verification, `@SpringBootTest` + `MockMvc` integration testing, JaCoCo `0.8.13` coverage analysis, and static code-quality scanning (PMD + SpotBugs + SonarQube config).

## Project Structure

```text
Assignment-8/
├── pom.xml
├── sonar-project.properties
├── README.md
├── ONE-PAGE-EXPLANATION.md
├── CODE_COVERAGE_AND_QUALITY_REPORT.md
├── sample-output.txt
└── src/
    ├── main/
    │   ├── java/com/hcl/assignment8/
    │   │   ├── Assignment8Application.java
    │   │   ├── controller/StudentController.java
    │   │   ├── dto/StudentDtos.java
    │   │   ├── exception/
    │   │   │   ├── DuplicateStudentException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── StudentNotFoundException.java
    │   │   ├── model/StudentEntity.java
    │   │   ├── repository/StudentRepository.java
    │   │   └── service/
    │   │       ├── GradeCalculator.java
    │   │       └── StudentRecordService.java
    │   └── resources/application.yml
    └── test/java/com/hcl/assignment8/
        ├── GradeCalculatorUnitTest.java
        ├── StudentRecordServiceMockitoTest.java
        └── StudentApiIntegrationTest.java
```

## How to Run Tests, Coverage & Quality Scans

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"

# Run JUnit 5 + Mockito + MockMvc tests and generate JaCoCo report
mvn clean test

# Run PMD and SpotBugs static analysis scans
mvn pmd:pmd spotbugs:spotbugs

# Optional: push metrics to local SonarQube server (if running at localhost:9000)
mvn verify sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<token>
```

## Reports & Evidence
- JaCoCo HTML Report: `target/site/jacoco/index.html`
- Detailed Coverage & Scan Findings: [CODE_COVERAGE_AND_QUALITY_REPORT.md](./CODE_COVERAGE_AND_QUALITY_REPORT.md)
- One-Page Summary: [ONE-PAGE-EXPLANATION.md](./ONE-PAGE-EXPLANATION.md)
- Captured Build & Scan Output: [sample-output.txt](./sample-output.txt)
