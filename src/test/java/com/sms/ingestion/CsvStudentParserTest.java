package com.sms.ingestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sms.model.Student;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class CsvStudentParserTest {

    private final CsvStudentParser parser = new CsvStudentParser();

    private ParseResult parse(String csv) throws IOException {
        return parser.parse(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void parsesValidRows() throws IOException {
        ParseResult result = parse(
                "rollNo,name,email,department,yearOfStudy,cgpa,phone\n"
                + "CSE1,Ravi Kumar,ravi@example.com,CSE,2,8.9,9876500101\n"
                + "ECE1,Divya Varma,divya@example.com,ECE,3,8.6,\n");
        assertEquals(2, result.totalRows());
        assertEquals(2, result.rows().size());
        assertTrue(result.errors().isEmpty());

        Student first = result.rows().get(0).student();
        assertEquals("CSE1", first.getRollNo());
        assertEquals(2, first.getYearOfStudy());
        assertEquals(8.9, first.getCgpa(), 0.0001);
        assertEquals("9876500101", first.getPhone());

        assertNull(result.rows().get(1).student().getPhone());
        assertEquals(3, result.rows().get(1).lineNumber());
    }

    @Test
    void headerNamesAreFlexible() throws IOException {
        ParseResult result = parse(
                "Roll No,Name,Email,Dept,Year,CGPA\n"
                + "CSE1,Ravi,ravi@example.com,CSE,1,7.5\n");
        assertEquals(1, result.rows().size());
        assertEquals("CSE", result.rows().get(0).student().getDepartment());
    }

    @Test
    void quotedValuesMayContainCommas() throws IOException {
        ParseResult result = parse(
                "rollNo,name,email,department,yearOfStudy,cgpa\n"
                + "MECH1,\"Reddy, Sai Kiran\",sai@example.com,MECH,4,6.5\n");
        assertEquals("Reddy, Sai Kiran", result.rows().get(0).student().getName());
    }

    @Test
    void badNumbersAreReportedWithLineNumbers() throws IOException {
        ParseResult result = parse(
                "rollNo,name,email,department,yearOfStudy,cgpa\n"
                + "CSE1,Ravi,ravi@example.com,CSE,two,8.0\n"
                + "CSE2,Anil,anil@example.com,CSE,2,abc\n");
        assertEquals(2, result.totalRows());
        assertEquals(0, result.rows().size());
        assertEquals(2, result.errors().size());
        assertTrue(result.errors().get(0).startsWith("Line 2"));
        assertTrue(result.errors().get(1).startsWith("Line 3"));
    }

    @Test
    void missingRequiredColumnStopsTheImport() throws IOException {
        ParseResult result = parse("rollNo,name\nCSE1,Ravi\n");
        assertEquals(0, result.rows().size());
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("missing required column"));
    }

    @Test
    void emptyFileIsReported() throws IOException {
        ParseResult result = parse("\n\n");
        assertEquals("The file is empty", result.errors().get(0));
    }

    @Test
    void byteOrderMarkIsIgnored() throws IOException {
        ParseResult result = parse("\uFEFFrollNo,name,email,department,yearOfStudy,cgpa\n"
                + "CSE1,Ravi,ravi@example.com,CSE,1,7.5\n");
        assertEquals(1, result.rows().size());
    }
}
