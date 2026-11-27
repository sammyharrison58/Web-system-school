package com.spas.crss.repository;

import com.spas.crss.model.Course;
import com.spas.crss.model.Registration;
import com.spas.crss.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByStudentAndStatus(User student, Registration.Status status);
    List<Registration> findByCourseAndStatus(Course course, Registration.Status status);
    List<Registration> findByStudent(User student);
    boolean existsByStudentAndCourseAndStatus(User student, Course course, Registration.Status status);
}
