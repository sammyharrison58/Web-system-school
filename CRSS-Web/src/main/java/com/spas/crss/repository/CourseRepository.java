package com.spas.crss.repository;

import com.spas.crss.model.Course;
import com.spas.crss.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseCode(String courseCode);
    List<Course> findBySemester(String semester);
    List<Course> findByLecturer(User lecturer);
}
