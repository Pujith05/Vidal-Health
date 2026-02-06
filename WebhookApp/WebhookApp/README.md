# Spring Boot Webhook Assessment App

This application automates the process of generating a webhook, selecting the correct SQL query based on a registration number, and submitting the solution.

## Prerequisites
- Java 17
- Maven

## Setup
1.  Navigate to the project directory: `C:/Intern/E.Sampath_250850120068_Vidal_Health/WebhookApp`
2.  Open `src/main/java/com/healthrx/assessment/service/WebhookExecutionService.java` to configure:
    - `STUDENT_REG_NO`: Your Registration Number (default: `REG12347`)
    - `STUDENT_NAME`: Your Name
    - `STUDENT_EMAIL`: Your Email

## Structure
- **AssessmentApplication.java**: Main entry point.
- **WebhookExecutionService.java**: Contains the core logic:
    - Generates webhook.
    - Selects Query 1 (Odd RegNo) or Query 2 (Even RegNo).
    - Submits the query.
- **Models**: internal data structures for JSON communication.

## How to Run
```bash
mvn clean package
java -jar target/assessment-0.0.1-SNAPSHOT.jar
```
Or run directly with Maven:
```bash
mvn spring-boot:run
```
