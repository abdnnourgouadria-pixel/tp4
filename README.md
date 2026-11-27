# TP 4 – From Class Diagrams to Java

Student: ______________________   Group: ______   Academic year 2026–2027

## Contents
```
tp4-library-model/
├── pom.xml                         Maven project (Java 17, JUnit 5)
├── run-tests.sh / run-tests.bat    run all tests (needs JDK 17+ and Maven)
├── src/main/java/library/model/    Author, Book, Copy, CopyStatus, Loan, Member,
│                                   Reservation, StudentMember, TeacherMember
├── src/test/java/library/model/    ModelTest.java (16 tests, Part E.1 included)
├── diagrams/                       library-model / library-design / object-diagram
│                                   (.puml source + .png export of each)
└── docs/
    ├── TP4-report.docx             navigability table, diagrams, answers (a)-(f)
    ├── navigability-table.md
    ├── answers-a-to-f.md           (English)  /  answers-a-to-f.ar.md (Arabic notes)
```

## Run
```
mvn test
```
or open the folder in IntelliJ / Eclipse / VS Code and run `ModelTest`.

## Notes on the PNG files
The `.puml` files are the PlantUML sources required by the TP. The `.png` files in
`diagrams/` were rendered from the same content with Graphviz; if you want the exact
PlantUML look, open each `.puml` in PlantUML and re-export the PNG over them.

## Git
```
git init
git add .
git commit -m "TP4: library model, tests and diagrams"
```
