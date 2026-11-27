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
        int newCredits = 0;

        for (String code : courseCodes) {
            Course course = courseRepo.findByCourseCode(code.trim().toUpperCase())
                    .orElse(null);
            if (course == null) {
                return "Error: Course " + code + " not found.";
            }
            if (!course.getSemester().equals(semester)) {
                return "Error: " + code + " is not offered this semester.";
            }
            if (registrationRepo.existsByStudentAndCourseAndStatus(student, course, Registration.Status.CONFIRMED)) {
                return "Error: You are already registered for " + code + ".";
            }
            toRegister.add(course);
            newCredits += course.getCreditHours();
        }

        int current = getCurrentCredits(student);
        if (current + newCredits > student.getMaxCredits()) {
            return "Error: Credit limit exceeded. Current: " + current +
                    ", Attempting: +" + newCredits + ", Max: " + student.getMaxCredits();
        }

        // Validate capacity, prerequisites, clashes
        for (Course course : toRegister) {
            if (!course.hasSeats()) {
                return "Error: Course is full – " + course.getCourseCode();
            }

            // Prerequisites
            List<String> missing = new ArrayList<>();
            for (String pre : course.getPrerequisites()) {
                boolean has = getConfirmedRegistrations(student).stream()
                        .anyMatch(r -> r.getCourse().getCourseCode().equals(pre));
                if (!has) missing.add(pre);
            }
            if (!missing.isEmpty()) {
                return "Error: Missing prerequisites for " + course.getCourseCode() +
                        ": " + String.join(", ", missing);
            }

            // Timetable clash
            String clash = checkClash(student, course);
            if (clash != null) return clash;
        }

        // All good – register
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

    private String checkClash(User student, Course newCourse) {
        Schedule newSch = newCourse.getSchedule();
        if (newSch == null) return null;

        for (Registration r : getConfirmedRegistrations(student)) {
            Schedule existing = r.getCourse().getSchedule();
            if (existing == null) continue;
            if (existing.getDay().equals(newSch.getDay()) &&
                    timesOverlap(existing.getStartTime(), existing.getEndTime(),
                            newSch.getStartTime(), newSch.getEndTime())) {
                return "Error: Timetable clash between " + r.getCourse().getCourseCode() +
                        " (" + existing.getTimeSlot() + ") and " + newCourse.getCourseCode() +
                        " (" + newSch.getTimeSlot() + ")";
            }
        }
        return null;
    }

    private boolean timesOverlap(String s1, String e1, String s2, String e2) {
        int start1 = toMinutes(s1), end1 = toMinutes(e1);
        int start2 = toMinutes(s2), end2 = toMinutes(e2);
        return start1 < end2 && start2 < end1;
    }

    private int toMinutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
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
