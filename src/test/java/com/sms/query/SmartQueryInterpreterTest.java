package com.sms.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SmartQueryInterpreterTest {

    private final SmartQueryInterpreter interpreter = new SmartQueryInterpreter();
    private final List<String> departments = List.of("CSE", "ECE", "IT", "MECH");

    @Test
    void listWithDepartmentAndStrictCgpa() {
        QuerySpec spec = interpreter.interpret("Show students in CSE above 8", departments);
        assertEquals(QueryIntent.LIST, spec.getIntent());
        assertEquals("CSE", spec.getDepartment());
        assertEquals(8.0, spec.getMinCgpa(), 0.0001);
        assertFalse(spec.isMinInclusive());
    }

    @Test
    void inclusiveMinimumCgpa() {
        QuerySpec spec = interpreter.interpret("students with cgpa at least 7.5", departments);
        assertEquals(7.5, spec.getMinCgpa(), 0.0001);
        assertTrue(spec.isMinInclusive());
    }

    @Test
    void countByOrdinalYear() {
        QuerySpec spec = interpreter.interpret("How many students are in 2nd year?", departments);
        assertEquals(QueryIntent.COUNT, spec.getIntent());
        assertEquals(2, spec.getYear());
    }

    @Test
    void yearGivenAsNumber() {
        QuerySpec spec = interpreter.interpret("list students in year 3", departments);
        assertEquals(3, spec.getYear());
    }

    @Test
    void finalYearMeansYearFour() {
        QuerySpec spec = interpreter.interpret("final year students", departments);
        assertEquals(4, spec.getYear());
    }

    @Test
    void topWithExplicitNumber() {
        QuerySpec spec = interpreter.interpret("top 3 students", departments);
        assertEquals(QueryIntent.TOP, spec.getIntent());
        assertEquals(3, spec.getLimit());
    }

    @Test
    void highestMeansOneStudent() {
        QuerySpec spec = interpreter.interpret("who has the highest cgpa in ECE", departments);
        assertEquals(QueryIntent.TOP, spec.getIntent());
        assertEquals(1, spec.getLimit());
        assertEquals("ECE", spec.getDepartment());
    }

    @Test
    void averageOfDepartment() {
        QuerySpec spec = interpreter.interpret("average cgpa of ECE", departments);
        assertEquals(QueryIntent.AVERAGE, spec.getIntent());
        assertEquals("ECE", spec.getDepartment());
    }

    @Test
    void belowCgpa() {
        QuerySpec spec = interpreter.interpret("students below 6", departments);
        assertEquals(6.0, spec.getMaxCgpa(), 0.0001);
        assertFalse(spec.isMaxInclusive());
    }

    @Test
    void nameFilter() {
        QuerySpec spec = interpreter.interpret("student named ravi in CSE", departments);
        assertEquals("ravi", spec.getNameContains());
        assertEquals("CSE", spec.getDepartment());
    }

    @Test
    void shortDepartmentCodeIsNotMatchedInsideNormalWords() {
        QuerySpec spec = interpreter.interpret("show me what it is", departments);
        assertNull(spec.getDepartment());
    }

    @Test
    void shortDepartmentCodeIsMatchedWhenWrittenAsCode() {
        QuerySpec spec = interpreter.interpret("students in IT", departments);
        assertEquals("IT", spec.getDepartment());
    }

    @Test
    void departmentAliasComputerScience() {
        QuerySpec spec = interpreter.interpret("computer science students", departments);
        assertEquals("CSE", spec.getDepartment());
    }

    @Test
    void numberFollowedByLettersIsNotACgpa() {
        QuerySpec spec = interpreter.interpret("students under 2nd year", departments);
        assertNull(spec.getMaxCgpa());
        assertEquals(2, spec.getYear());
    }
}
