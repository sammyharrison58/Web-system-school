package com.spas.crss.controller;

import com.spas.crss.model.*;
import com.spas.crss.repository.*;
import com.spas.crss.service.ScheduleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cod")
public class CodController {

    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final RegistrationRepository registrationRepo;
    private final ScheduleService scheduleService;
    private static final String SEMESTER = "2026/2027 Sem 1";

    public CodController(UserRepository userRepo, CourseRepository courseRepo,
                         RegistrationRepository registrationRepo, ScheduleService scheduleService) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.registrationRepo = registrationRepo;
        this.scheduleService = scheduleService;
    }

    private User currentUser(Authentication auth) {
        return userRepo.findByUsername(auth.getName()).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("cod", currentUser(auth));
        model.addAttribute("courseCount", courseRepo.findBySemester(SEMESTER).size());
        model.addAttribute("studentCount", userRepo.findByRole(User.Role.STUDENT).size());
        model.addAttribute("lecturerCount", userRepo.findByRole(User.Role.LECTURER).size());
        model.addAttribute("regCount", registrationRepo.findAll().stream()
                .filter(r -> r.getStatus() == Registration.Status.CONFIRMED).count());
        return "cod/dashboard";
    }

    @GetMapping("/courses")
    public String courses(Authentication auth, Model model) {
        model.addAttribute("cod", currentUser(auth));
        model.addAttribute("courses", courseRepo.findBySemester(SEMESTER));
        model.addAttribute("lecturers", userRepo.findByRole(User.Role.LECTURER));
        return "cod/courses";
    }

    @PostMapping("/courses/add")
    public String addCourse(@RequestParam String courseCode,
                            @RequestParam String title,
                            @RequestParam int creditHours,
                            @RequestParam int capacity,
                            @RequestParam(required = false) String prerequisites,
                            RedirectAttributes ra) {
        if (courseRepo.findByCourseCode(courseCode.toUpperCase()).isPresent()) {
            ra.addFlashAttribute("error", "Course code already exists.");
            return "redirect:/cod/courses";
        }
        Course c = new Course(courseCode.toUpperCase(), title, creditHours, capacity, SEMESTER);
        if (prerequisites != null && !prerequisites.isBlank()) {
            for (String p : prerequisites.split(",")) {
                c.getPrerequisites().add(p.trim().toUpperCase());
            }
        }
        courseRepo.save(c);
        ra.addFlashAttribute("success", "Course " + c.getCourseCode() + " added.");
        return "redirect:/cod/courses";
    }

    @PostMapping("/courses/assign")
    public String assignLecturer(@RequestParam Long courseId,
                                 @RequestParam Long lecturerId,
                                 RedirectAttributes ra) {
        Course course = courseRepo.findById(courseId).orElseThrow();
        User lecturer = userRepo.findById(lecturerId).orElseThrow();
        course.setLecturer(lecturer);
        courseRepo.save(course);
        ra.addFlashAttribute("success", "Assigned " + lecturer.getFullName() + " to " + course.getCourseCode());
        return "redirect:/cod/courses";
    }

    @PostMapping("/schedule/generate")
    public String generateSchedule(RedirectAttributes ra) {
        String result = scheduleService.generateSchedule(SEMESTER);
        if (result.startsWith("Error")) {
            ra.addFlashAttribute("error", result);
        } else {
            ra.addFlashAttribute("success", result);
        }
        return "redirect:/cod/courses";
    }

    @GetMapping("/enrolments")
    public String enrolments(Authentication auth, Model model) {
        model.addAttribute("cod", currentUser(auth));
        model.addAttribute("registrations", registrationRepo.findAll());
        return "cod/enrolments";
    }

    @GetMapping("/students")
    public String students(Authentication auth, Model model) {
        model.addAttribute("cod", currentUser(auth));
        model.addAttribute("students", userRepo.findByRole(User.Role.STUDENT));
        return "cod/students";
    }

    @PostMapping("/students/credits")
    public String setCredits(@RequestParam Long studentId,
                             @RequestParam int minCredits,
                             @RequestParam int maxCredits,
                             RedirectAttributes ra) {
        User student = userRepo.findById(studentId).orElseThrow();
        student.setMinCredits(minCredits);
        student.setMaxCredits(maxCredits);
        userRepo.save(student);
        ra.addFlashAttribute("success", "Credit limits updated for " + student.getFullName());
        return "redirect:/cod/students";
    }

    @GetMapping("/staff")
    public String staff(Authentication auth, Model model) {
        model.addAttribute("cod", currentUser(auth));
        model.addAttribute("lecturers", userRepo.findByRole(User.Role.LECTURER));
        model.addAttribute("timetablers", userRepo.findByRole(User.Role.TIMETABLER));
        return "cod/staff";
    }

    @PostMapping("/staff/assign-timetabler")
    public String assignTimetabler(@RequestParam Long userId, RedirectAttributes ra) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) {
            ra.addFlashAttribute("error", "User not found.");
            return "redirect:/cod/staff";
        }
        if (user.getRole() == User.Role.COD) {
            ra.addFlashAttribute("error", "Cannot change CoD role.");
            return "redirect:/cod/staff";
        }
        user.setRole(User.Role.TIMETABLER);
        userRepo.save(user);
        ra.addFlashAttribute("success", user.getFullName() + " is now a Time Tabler.");
        return "redirect:/cod/staff";
    }

    @PostMapping("/staff/remove-timetabler")
    public String removeTimetabler(@RequestParam Long userId, RedirectAttributes ra) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null || user.getRole() != User.Role.TIMETABLER) {
            ra.addFlashAttribute("error", "Not a Time Tabler.");
            return "redirect:/cod/staff";
        }
        // Revert to Lecturer as default supporting role
        user.setRole(User.Role.LECTURER);
        userRepo.save(user);
        ra.addFlashAttribute("success", user.getFullName() + " role changed to Lecturer.");
        return "redirect:/cod/staff";
    }
}
