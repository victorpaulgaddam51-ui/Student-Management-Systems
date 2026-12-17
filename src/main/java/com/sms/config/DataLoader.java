package com.sms.config;

import com.sms.model.Student;
import com.sms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Adds sample students on the first start so the dashboard is not empty. */
@Component
public class DataLoader implements CommandLineRunner {

    private final StudentRepository repository;

    @Value("${sms.seed-data:true}")
    private boolean seedData;

    public DataLoader(StudentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (!seedData || repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new Student("CSE101", "Ravi Kumar", "ravi.kumar@example.com", "CSE", 2, 8.9, "9876500101"),
                new Student("CSE102", "Anjali Reddy", "anjali.reddy@example.com", "CSE", 3, 9.3, "9876500102"),
                new Student("CSE103", "Suresh Babu", "suresh.babu@example.com", "CSE", 4, 7.4, null),
                new Student("CSE104", "Priya Sharma", "priya.sharma@example.com", "CSE", 1, 8.1, "9876500104"),
                new Student("ECE201", "Karthik Naidu", "karthik.naidu@example.com", "ECE", 2, 7.8, "9876500201"),
                new Student("ECE202", "Divya Varma", "divya.varma@example.com", "ECE", 3, 8.6, "9876500202"),
                new Student("ECE203", "Mohan Rao", "mohan.rao@example.com", "ECE", 4, 6.2, null),
                new Student("EEE301", "Lakshmi Devi", "lakshmi.devi@example.com", "EEE", 1, 9.0, "9876500301"),
                new Student("EEE302", "Venkat Raju", "venkat.raju@example.com", "EEE", 2, 5.8, "9876500302"),
                new Student("MECH401", "Rahul Verma", "rahul.verma@example.com", "MECH", 3, 7.1, "9876500401"),
                new Student("MECH402", "Sneha Patel", "sneha.patel@example.com", "MECH", 2, 8.4, null),
                new Student("CIVIL501", "Arjun Singh", "arjun.singh@example.com", "CIVIL", 4, 6.9, "9876500501"),
                new Student("IT601", "Meena Iyer", "meena.iyer@example.com", "IT", 1, 9.5, "9876500601"),
                new Student("IT602", "Harish Goud", "harish.goud@example.com", "IT", 2, 7.6, "9876500602"),
                new Student("IT603", "Pooja Nair", "pooja.nair@example.com", "IT", 3, 8.2, null)
        ));
    }
}
