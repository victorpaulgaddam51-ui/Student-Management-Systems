# Student Management System

Full-stack Java Spring Boot application for managing student records with CRUD operations,
CSV import, analytics dashboards, search/filtering, and rule-based natural-language queries.

**Backend:** Java 17, Spring Boot 3, Spring Data JPA (Hibernate), Bean Validation, REST API
**Database:** H2 (file based, works with no setup). MySQL is supported by changing `application.properties`
**Frontend:** HTML, CSS and plain JavaScript (served by Spring Boot, no build step)
**Build tool:** Maven

---

## 1. How to run

You need **JDK 17 or newer** and **Maven 3.9+** (or an IDE that includes Maven: IntelliJ IDEA, Eclipse/STS,
or VS Code with the "Extension Pack for Java" and "Spring Boot Extension Pack").

```bash
cd student-management-system
mvn spring-boot:run
```

Then open **http://localhost:8080** in your browser.

* 15 sample students are loaded the first time (set `sms.seed-data=false` in `application.properties` to turn this off).
* Data is stored in the `data/` folder, so it is still there after a restart. Delete that folder to start fresh.
* Database browser: http://localhost:8080/h2-console  (JDBC URL `jdbc:h2:file:./data/sms-db`, user `sa`, empty password).
  Stop the app before deleting `data/`.
* Run the tests: `mvn test`
* Build a runnable jar: `mvn clean package`, then `java -jar target/student-management-system-1.0.0.jar`

### Using MySQL instead of H2
1. Install MySQL and make sure it is running.
2. In `src/main/resources/application.properties`, comment out the H2 lines and uncomment the MySQL block
   (set your username and password). The database `sms_db` is created automatically.
3. Run the app again. The MySQL driver is already in `pom.xml`.

---

## 2. Features

| Feature | Where |
|---|---|
| Add, edit, delete students with validation (roll number, email, year 1 to 4, CGPA 0 to 10, 10 digit phone) | Students table and form |
| Search by name, roll number or email, and filter by department | Toolbar above the table |
| Duplicate protection for roll number and email | Service layer and database unique constraints |
| Import students from a CSV file, with a report of every row that was skipped and why | "Import CSV" button |
| Dashboard: total, average CGPA, departments, topper, charts by department and performance | Top of the page |
| Ask questions such as "top 3 students" or "students in CSE above 8" | "Ask a question" panel |
| Clear JSON error messages shown next to the wrong field | Global exception handler |

---

## 3. Architecture

The project is split into small modules with one job each, so each part can be understood, tested and replaced on its own.

```
Browser (HTML, CSS, JavaScript)
        |  REST / JSON
        v
Controllers   StudentController  ImportController  AnalyticsController  QueryController
        v
Services      StudentService  ImportService  AnalyticsService  SmartQueryService
        v
Repository    StudentRepository (Spring Data JPA)  -->  H2 / MySQL

Plain Java modules (no Spring, no database, easy to unit test):
  ingestion/   CsvStudentParser                                  data ingestion
  processing/  AnalyticsCalculator, PerformanceBand              data processing
  query/       SmartQueryInterpreter -> QueryEngine -> QueryResponseGenerator
               (understand the question)  (run it)    (write the reply)
```

**Data flow examples**

* *CSV import:* file -> `ImportController` -> `ImportService` -> `CsvStudentParser` (ingestion) -> normalise and validate each row ->
  `StudentService.create` -> database -> import report.
* *Question:* text -> `QueryController` -> `SmartQueryService` -> `SmartQueryInterpreter` (what is being asked) -> `QueryEngine` (filter and sort)
  -> `QueryResponseGenerator` (sentence) -> JSON reply.

### About the "Ask a question" feature
It is **rule-based text processing**, not machine learning or an AI model. It recognises a fixed set of phrases and nothing else.
No AI/ML library is used anywhere in this project. If your resume mentions AI/ML libraries, be ready to explain exactly what you used;
you can extend this module by adding a real library or API later.

Phrases it understands (case does not matter, department codes come from the data):

| Kind | Examples |
|---|---|
| List | `students in CSE`, `show students in year 3`, `computer science students` |
| Count | `how many students in year 2`, `count students in IT`, `number of students below 6` |
| Average | `average cgpa of ECE`, `mean cgpa in year 4` |
| Top / bottom | `top 3 students`, `who has the highest cgpa in CSE`, `lowest 5 students`, `topper` |
| CGPA filters | `above 8`, `over 8.5`, `at least 7.5`, `>= 7`, `below 6`, `under 6.5`, `at most 7`, `< 5` |
| Year | `year 2`, `2nd year`, `second year`, `final year` |
| Name | `student named ravi`, `called anjali` |

Filters can be combined: `top 2 students in ECE year 2`, `students in CSE above 8`.

---

## 4. REST API

Base URL: `http://localhost:8080/api`

| Method | URL | Purpose | Success |
|---|---|---|---|
| GET | `/students?q=ravi&department=CSE` | List students (both parameters optional) | 200 |
| GET | `/students/{id}` | One student | 200 / 404 |
| GET | `/students/departments` | List of departments | 200 |
| POST | `/students` | Create a student (JSON body) | 201 / 400 / 409 |
| PUT | `/students/{id}` | Update a student | 200 / 400 / 404 / 409 |
| DELETE | `/students/{id}` | Delete a student | 204 / 404 |
| POST | `/import` | Upload a CSV (form field `file`) | 200 / 400 |
| GET | `/analytics` | Dashboard statistics | 200 |
| POST | `/query` | Body `{"question": "top 3 students"}` | 200 / 400 |

Create a student with curl:

```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"rollNo":"CSE200","name":"Asha Rani","email":"asha@example.com","department":"CSE","yearOfStudy":2,"cgpa":8.4,"phone":"9876543210"}'
```

Ask a question:

```bash
curl -X POST http://localhost:8080/api/query -H "Content-Type: application/json" -d '{"question":"top 3 students"}'
```

A validation error looks like this (HTTP 400):

```json
{ "status": 400, "error": "Bad Request", "message": "Please correct the highlighted fields",
  "fieldErrors": { "cgpa": "CGPA must be between 0 and 10" } }
```

### CSV format
First line is the header (any column order; spaces and capitals are ignored). `phone` is optional.
A sample file is in `sample-data/students.csv`.

```csv
rollNo,name,email,department,yearOfStudy,cgpa,phone
CSE105,Nikhil Chowdary,nikhil.chowdary@example.com,CSE,2,8.7,9876500105
MECH403,"Reddy, Sai Kiran",sai.kiran@example.com,MECH,4,6.5,
```

---

## 5. Project structure

```
student-management-system/
  pom.xml
  sample-data/students.csv
  src/main/java/com/sms/
    StudentManagementApplication.java     entry point
    model/Student.java                    JPA entity + validation rules
    repository/StudentRepository.java     Spring Data JPA queries
    service/                              business logic (Student, Import, Analytics, SmartQuery)
    controller/                           REST controllers
    exception/                            custom exceptions + global handler
    config/DataLoader.java                sample data on first start
    ingestion/                            CSV parsing
    processing/                           statistics
    query/                                question understanding, execution, reply
  src/main/resources/
    application.properties
    static/index.html, css/style.css, js/app.js
  src/test/java/com/sms/                  JUnit 5 tests (query, ingestion, processing)
```

---

## 6. Things you should be able to explain (interview preparation)

Read the code until you can explain each of these in your own words:

1. What `@RestController`, `@Service`, `@Repository`-style interfaces and dependency injection (constructor injection) do.
2. How `@Entity`, `@Id`, `@GeneratedValue` and `@Column` map `Student` to a table, and what `spring.jpa.hibernate.ddl-auto=update` does.
3. How `@Valid` and the constraint annotations (`@NotBlank`, `@Email`, `@Min`, ...) work, and how the field errors reach the browser.
4. Why duplicates are checked in the service **and** protected by unique constraints in the database.
5. The difference between `GET`, `POST`, `PUT`, `DELETE` and why `201` and `204` are returned.
6. Why ingestion, processing and query logic are plain Java classes separate from Spring (testability, replaceability).
7. How the rule-based interpreter works, its limits, and how you would improve it.
8. How you would add: login (Spring Security), pagination, a `Course` entity with a one-to-many relationship, or a Docker file.

## 7. Known limitations (good "future work" answers)

* No login or roles: anyone who can open the page can edit data.
* The whole list is returned at once (no pagination), which is fine for hundreds of students, not millions.
* Student entity doubles as the API object. In a larger project you would add separate DTO classes.
* The question feature is rule-based and English only.
