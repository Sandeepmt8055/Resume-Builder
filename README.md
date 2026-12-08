# Resume Builder — Java + JavaFX

Desktop micro-project developed with Java 25, JavaFX 25.0.1 and Java File I/O. No database is used.

## Run in VS Code
1. Extract the ZIP and open the `ResumeBuilder_Project` folder (the folder containing `pom.xml`).
2. Install the VS Code **Extension Pack for Java**.
3. Ensure JDK 25 and Apache Maven 3.9+ are installed.
4. In the VS Code terminal run:
   ```bash
   mvn clean javafx:run
   ```

Maven downloads JavaFX dependencies on the first run. Internet access is required for that first build.

## Features
- Personal information, professional summary, education, skills, projects, experience and certifications.
- Resume preview.
- Save and load with Java File I/O.
- Export as TXT and print.
- Clear form.

## Storage
The application creates `data/resumes.csv`. It stores one editable resume record. Text fields are Base64 encoded within CSV columns to preserve commas and line breaks. This is a local CSV file, not a database.

## Structure
```text
ResumeBuilder_Project/
├── pom.xml
├── README.md
└── src/main/java/com/vvitu/resumebuilder/
    ├── Resume.java
    ├── ResumeFileHandler.java
    └── ResumeBuilderApp.java
```
