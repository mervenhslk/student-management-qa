# Student Management System – Software Testing & QA

A comprehensive Java/Maven software testing project demonstrating **Unit Testing, White-Box Testing, Decision Table Testing, Mutation Testing, and Pair-Wise Integration Testing** on a Student & Course Management System.

## 🛠️ Tech Stack & Tools
- **Language & Build:** Java 19, Maven
- **Testing Frameworks:** JUnit 5 (Jupiter & Platform Suite), Mockito
- **Coverage & Analysis:** JaCoCo, PITest (Mutation Testing), PlantUML

## 📊 Testing Highlights & Metrics
| Testing Phase | Technique / Tool | Key Results |
| :--- | :--- | :--- |
| **Unit Testing** | JUnit 5 (`@ParameterizedTest`, assertions) | Boundary value & exception handling for `Student`, `Course`, `StudentManager` |
| **White-Box Testing** | Basis Path Testing & Cyclomatic Complexity | **CC = 5** (`addStudentValidated`) & **CC = 6** (`registerStudentAdvanced`); **11 basis paths** |
| **Code Coverage** | JaCoCo / IntelliJ Coverage | **100% Line & Branch Coverage** |
| **Mutation Testing** | PITest | **87% & 93% Mutation Coverage** (Test Strength: **90% & 95%**) |
| **Decision Table** | Rule-based validation | Duplicate, null, capacity, and negative ID checks |
| **Integration Testing** | Mockito (`@Mock`, `@InjectMocks`) | **23 integration test cases** across 5 test sets (Pair-Wise / Sandwich approach) |

## 📁 Project Structure
```text
├── src/
│   ├── main/java/org/example/
│   │   ├── Course.java
│   │   ├── Student.java
│   │   └── StudentManager.java
│   └── test/java/org/example/
│       ├── AdvancedRegistrationTest.java
│       ├── AllTestSuite.java
│       ├── CourseManagerDecisionTableTest.java
│       ├── CourseManagerTest.java
│       ├── CourseValidatedTest.java
│       ├── StudentManagerIntegrationTest.java
│       └── StudentTest.java
├── callgraph.puml
└── pom.xml
```
## How to Run Tests
Make sure you have **Java 19+** and **Maven** installed.

    # Run all unit, white-box, and integration tests + generate JaCoCo report
    mvn test

    # Run PITest mutation testing
    mvn org.pitest:pitest-maven:mutationCoverage
