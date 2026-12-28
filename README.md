
# CodePulse – Java Code Quality Analyzer

CodePulse is a web-based Java static code analysis tool built using Spring Boot. It helps developers identify common code-quality issues and understand possible improvements in their Java source code.

## Features

- Upload Java source files for analysis.
- Detect `System.out` statements.
- Identify TODO and FIXME comments.
- Detect repeated code lines.
- Identify empty catch blocks.
- Detect methods longer than 40 lines.
- Count classes, methods, and lines of code.
- Generate a code-quality score.
- Display analysis results through a web interface.

## Technology Stack

- Java 17
- Spring Boot
- JavaParser
- HTML
- CSS
- JavaScript
- Maven

## Project Structure

```text
CodePulse/
├── src/
│   ├── main/
│   │   ├── java/com/codepulse/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   └── service/
│   │   └── resources/static/
│   └── test/java/com/codepulse/service/
├── pom.xml
└── README.md
```

## How to Run

1. Install JDK 17 and Maven.
2. Clone this repository.
3. Open the project in an IDE such as IntelliJ IDEA or Eclipse.
4. Run `CodePulseApplication.java`.
5. Open `http://localhost:8080` in your browser.
6. Upload a `.java` file and click **Analyze Code**.

## API Endpoint

`POST /api/analyze`

Accepts a Java source file using multipart form data with the field name `file`.

## Limitations

- This project performs static analysis; it does not execute uploaded code.
- It detects selected common code-quality patterns, not every possible bug.
- The quality score is a simple heuristic, not an industry-standard metric.

## Author

Keerthika A.
