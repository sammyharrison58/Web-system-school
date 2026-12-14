package com.spas.crss.service;

import com.spas.crss.model.Course;
import com.spas.crss.model.Registration;
import com.spas.crss.model.Schedule;
import com.spas.crss.model.User;
import com.spas.crss.repository.CourseRepository;
import com.spas.crss.repository.RegistrationRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegistrationServiceTest {

    @Test
    void registerAllowsCourseWithoutEligibilityCriteria() {
        RegistrationRepository registrationRepo = mock(RegistrationRepository.class);
        CourseRepository courseRepo = mock(CourseRepository.class);
        RegistrationService service = new RegistrationService(registrationRepo, courseRepo);

        User student = new User("STU001", "password", "Student", "student@example.com",
                User.Role.STUDENT, "Computer Science");
        student.setMaxCredits(1);

        Course course = new Course("CCS3201", "Software Engineering", 6, 1, "Other Semester");
        course.setRemainingSeats(0);
        course.setPrerequisites(List.of("CCS3101"));
        course.setSchedule(new Schedule("Monday", "08:00", "10:00", "Lab A"));

        when(courseRepo.findByCourseCode("CCS3201")).thenReturn(Optional.of(course));
        when(registrationRepo.existsByStudentAndCourseAndStatus(
                student, course, Registration.Status.CONFIRMED)).thenReturn(true);
        when(registrationRepo.findByStudentAndStatus(student, Registration.Status.CONFIRMED))
                .thenReturn(List.of());

        String result = service.register(student, List.of("CCS3201"), "2026/2027 Sem 1");

        assertTrue(result.startsWith("Successfully registered for"));
        verify(registrationRepo).save(any(Registration.class));
        verify(courseRepo).save(course);
    }
}
