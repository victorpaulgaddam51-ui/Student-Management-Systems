package com.sms.repository;

import com.sms.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Data access layer. Spring Data JPA generates the implementation at start-up. */
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByRollNoIgnoreCase(String rollNo);

    Optional<Student> findByEmailIgnoreCase(String email);

    @Query("select s from Student s where lower(s.name) like lower(concat('%', :q, '%')) "
            + "or lower(s.rollNo) like lower(concat('%', :q, '%')) "
            + "or lower(s.email) like lower(concat('%', :q, '%'))")
    List<Student> search(@Param("q") String q);

    @Query("select distinct s.department from Student s order by s.department")
    List<String> findDepartments();
}
