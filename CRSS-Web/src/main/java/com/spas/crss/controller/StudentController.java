package com.spas.crss.controller;

import com.spas.crss.model.*;
import com.spas.crss.repository.CourseRepository;
import com.spas.crss.repository.UserRepository;
import com.spas.crss.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final RegistrationService registrationService;
    private static final String SEMESTER = "2026/2027 Sem 1";

    public StudentController(UserRepository userRepo, CourseRepository courseRepo,
                             RegistrationService registrationService) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.registrationService = registrationService;
    }

    private User currentUser(Authentication auth) {
        return userRepo.findByUsername(auth.getName()).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User student = currentUser(auth);
        List<Registration> regs = registrationService.getConfirmedRegistrations(student);
        model.addAttribute("student", student);
        model.addAttribute("registrations", regs);
        model.addAttribute("credits", registrationService.getCurrentCredits(student));
        model.addAttribute("semester", SEMESTER);
        return "student/dashboard";
    }

    @GetMapping("/courses")
    public String courses(Authentication auth, Model model) {
        User student = currentUser(auth);
        List<Course> all = courseRepo.findBySemester(SEMESTER);
        Set<String> registeredCodes = registrationService.getConfirmedRegistrations(student).stream()
                .map(r -> r.getCourse().getCourseCode())
                .collect(Collectors.toSet());

        model.addAttribute("student", student);
        model.addAttribute("courses", all);
        model.addAttribute("registeredCodes", registeredCodes);
        model.addAttribute("semester", SEMESTER);
        return "student/courses";
    }

    @PostMapping("/register")
    public String register(@RequestParam(value = "courseCodes", required = false) List<String> courseCodes,
                           Authentication auth, RedirectAttributes ra) {
        if (courseCodes == null || courseCodes.isEmpty()) {
            ra.addFlashAttribute("error", "Please select at least one course.");
            return "redirect:/student/courses";
        }
        User student = currentUser(auth);
        String result = registrationService.register(student, courseCodes, SEMESTER);
        if (result.startsWith("Error")) {
            ra.addFlashAttribute("error", result);
        } else {
            ra.addFlashAttribute("success", result);
        }
        return "redirect:/student/courses";
    }

    @GetMapping("/timetable")
    public String timetable(Authentication auth, Model model) {
        User student = currentUser(auth);
        List<Registration> regs = registrationService.getConfirmedRegistrations(student);

        Map<String, List<Map<String, String>>> byDay = new LinkedHashMap<>();
        for (String d : List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")) {
            byDay.put(d, new ArrayList<>());
        }

        for (Registration r : regs) {
            Course c = r.getCourse();
            Schedule s = c.getSchedule();
            if (s != null) {
                Map<String, String> entry = new HashMap<>();
                entry.put("time", s.getStartTime() + "–" + s.getEndTime());
                entry.put("code", c.getCourseCode());
                entry.put("title", c.getTitle());
                entry.put("room", s.getRoom());
                byDay.get(s.getDay()).add(entry);
            }
        }

        model.addAttribute("student", student);
        model.addAttribute("timetable", byDay);
        model.addAttribute("registrations", regs);
        model.addAttribute("credits", registrationService.getCurrentCredits(student));
        return "student/timetable";
    }

    @PostMapping("/drop")
    public String drop(@RequestParam String courseCode, Authentication auth, RedirectAttributes ra) {
        User student = currentUser(auth);
        String result = registrationService.dropCourse(student, courseCode);
        if (result.startsWith("Error")) {
            ra.addFlashAttribute("error", result);
        } else {
            ra.addFlashAttribute("success", result);
        }
        return "redirect:/student/dashboard";
    }
}
