package com.sms.service;

import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Student;
import com.sms.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Business logic for students: CRUD, search, normalisation and duplicate checks. */
@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> findAll(String search, String department) {
        List<Student> base = (search == null || search.isBlank())
                ? repository.findAll(Sort.by("rollNo"))
                : repository.search(search.trim());

        return base.stream()
                .filter(s -> department == null || department.isBlank()
                        || s.getDepartment().equalsIgnoreCase(department.trim()))
                .sorted(Comparator.comparing(Student::getRollNo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Student getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }

    public Student create(Student input) {
        normalize(input);
        input.setId(null);
        checkDuplicates(input, null);
        return repository.save(input);
    }

    public Student update(Long id, Student input) {
        Student existing = getById(id);
        normalize(input);
        checkDuplicates(input, id);

        existing.setRollNo(input.getRollNo());
        existing.setName(input.getName());
        existing.setEmail(input.getEmail());
        existing.setDepartment(input.getDepartment());
        existing.setYearOfStudy(input.getYearOfStudy());
        existing.setCgpa(input.getCgpa());
        existing.setPhone(input.getPhone());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    public List<String> departments() {
        return repository.findDepartments();
    }

    /** Cleans user input so "  cse " and "CSE" are treated as the same department, etc. */
    public void normalize(Student s) {
        if (s.getRollNo() != null) {
            s.setRollNo(s.getRollNo().trim().toUpperCase(Locale.ROOT));
        }
        if (s.getName() != null) {
            s.setName(s.getName().trim());
        }
        if (s.getEmail() != null) {
            s.setEmail(s.getEmail().trim().toLowerCase(Locale.ROOT));
        }
        if (s.getDepartment() != null) {
            s.setDepartment(s.getDepartment().trim().toUpperCase(Locale.ROOT));
        }
        if (s.getPhone() != null) {
            String phone = s.getPhone().trim();
            s.setPhone(phone.isEmpty() ? null : phone);
        }
    }

    private void checkDuplicates(Student s, Long selfId) {
        repository.findByRollNoIgnoreCase(s.getRollNo())
                .filter(other -> !other.getId().equals(selfId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Roll number " + s.getRollNo() + " already exists");
                });
        repository.findByEmailIgnoreCase(s.getEmail())
                .filter(other -> !other.getId().equals(selfId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Email " + s.getEmail() + " is already used");
                });
    }
}
