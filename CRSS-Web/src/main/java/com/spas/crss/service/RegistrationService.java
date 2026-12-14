package com.spas.crss.service;

import com.spas.crss.model.*;
import com.spas.crss.repository.CourseRepository;
import com.spas.crss.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepo;
    private final CourseRepository courseRepo;

    public RegistrationService(RegistrationRepository registrationRepo, CourseRepository courseRepo) {
        this.registrationRepo = registrationRepo;
        this.courseRepo = courseRepo;
    }

    public List<Registration> getConfirmedRegistrations(User student) {
        return registrationRepo.findByStudentAndStatus(student, Registration.Status.CONFIRMED);
    }

    public int getCurrentCredits(User student) {
        return getConfirmedRegistrations(student).stream()
                .mapToInt(r -> r.getCourse().getCreditHours())
                .sum();
    }

    @Transactional
    public String register(User student, List<String> courseCodes, String semester) {
        List<Course> toRegister = new ArrayList<>();

        for (String code : courseCodes) {
            Course course = courseRepo.findByCourseCode(code.trim().toUpperCase())
                    .orElse(null);
            if (course == null) {
                return "Error: Course " + code + " not found.";
            }
            toRegister.add(course);
        }

        StringBuilder msg = new StringBuilder("Successfully registered for:\n");
        for (Course course : toRegister) {
            Registration reg = new Registration(student, course, semester);
            registrationRepo.save(reg);
            course.decreaseSeats();
            courseRepo.save(course);
            msg.append("• ").append(course.getCourseCode())
                    .append(" – ").append(course.getTitle()).append("\n");
        }
        msg.append("New total credits: ").append(getCurrentCredits(student));
        return msg.toString();
    }

    @Transactional
    public String dropCourse(User student, String courseCode) {
        List<Registration> regs = getConfirmedRegistrations(student);
        Registration found = regs.stream()
                .filter(r -> r.getCourse().getCourseCode().equalsIgnoreCase(courseCode))
                .findFirst()
                .orElse(null);

        if (found == null) {
            return "Error: You are not registered for " + courseCode;
        }

        found.setStatus(Registration.Status.DROPPED);
        registrationRepo.save(found);
        found.getCourse().increaseSeats();
        courseRepo.save(found.getCourse());
        return "Successfully dropped " + courseCode + ". Seat restored.";
    }

    public List<User> getStudentsInCourse(Course course) {
        return registrationRepo.findByCourseAndStatus(course, Registration.Status.CONFIRMED)
                .stream()
                .map(Registration::getStudent)
                .toList();
    }
}
