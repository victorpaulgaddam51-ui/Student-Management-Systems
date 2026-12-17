package com.sms.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sms.model.Student;
import java.util.List;
import org.junit.jupiter.api.Test;

class QueryEngineAndResponseTest {

    private final SmartQueryInterpreter interpreter = new SmartQueryInterpreter();
    private final QueryEngine engine = new QueryEngine();
    private final QueryResponseGenerator generator = new QueryResponseGenerator();

    private final List<Student> students = List.of(
            new Student("CSE1", "Ravi Kumar", "ravi@example.com", "CSE", 2, 8.9, null),
            new Student("CSE2", "Anjali Reddy", "anjali@example.com", "CSE", 3, 9.3, null),
            new Student("CSE3", "Suresh Babu", "suresh@example.com", "CSE", 4, 7.4, null),
            new Student("ECE1", "Karthik Naidu", "karthik@example.com", "ECE", 2, 7.8, null),
            new Student("ECE2", "Mohan Rao", "mohan@example.com", "ECE", 4, 6.2, null));
    private final List<String> departments = List.of("CSE", "ECE");

    private QueryResponse ask(String question) {
        QuerySpec spec = interpreter.interpret(question, departments);
        return generator.generate(question, spec, engine.filter(spec, students));
    }

    @Test
    void filtersByDepartmentAndCgpa() {
        QueryResponse response = ask("students in CSE above 8");
        assertEquals(2, response.matchCount());
        assertEquals("Found 2 students (department CSE, CGPA above 8).", response.answer());
    }

    @Test
    void countsStudentsInAYear() {
        QueryResponse response = ask("how many students in year 2");
        assertEquals("There are 2 students matching your question (year 2).", response.answer());
    }

    @Test
    void singularCountSentence() {
        QueryResponse response = ask("how many students in ECE year 4");
        assertEquals("There is 1 student matching your question (department ECE, year 4).", response.answer());
    }

    @Test
    void averageCgpaOfDepartment() {
        QueryResponse response = ask("average cgpa of CSE");
        assertEquals("The average CGPA of the 3 matching students is 8.53 (department CSE).", response.answer());
    }

    @Test
    void topStudentsAreSortedByCgpa() {
        QueryResponse response = ask("top 2 students");
        assertEquals(2, response.students().size());
        assertEquals("Anjali Reddy", response.students().get(0).getName());
        assertEquals("Ravi Kumar", response.students().get(1).getName());
        assertEquals("Top 2 students by CGPA: Anjali Reddy (9.30), Ravi Kumar (8.90).", response.answer());
    }

    @Test
    void lowestStudent() {
        QueryResponse response = ask("who has the lowest cgpa");
        assertEquals("Lowest student by CGPA: Mohan Rao (6.20).", response.answer());
    }

    @Test
    void noMatchesGivesFriendlyMessage() {
        QueryResponse response = ask("students in CSE above 9.5");
        assertEquals(0, response.matchCount());
        assertTrue(response.answer().startsWith("No students match your question"));
    }

    @Test
    void averageWithNoMatches() {
        QueryResponse response = ask("average cgpa of CSE below 5");
        assertTrue(response.answer().contains("no average"));
    }

    @Test
    void nameFilterFindsStudent() {
        QueryResponse response = ask("student named anjali");
        assertEquals(1, response.matchCount());
        assertEquals("CSE2", response.students().get(0).getRollNo());
    }
}
