package com.spas.crss.controller;

import com.spas.crss.model.*;
import com.spas.crss.repository.CourseRepository;
import com.spas.crss.repository.UserRepository;
import com.spas.crss.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/lecturer")
public class LecturerController {

    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final RegistrationService registrationService;

    public LecturerController(UserRepository userRepo, CourseRepository courseRepo,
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
        User lecturer = currentUser(auth);
        List<Course> courses = courseRepo.findByLecturer(lecturer);
        model.addAttribute("lecturer", lecturer);
        model.addAttribute("courses", courses);
        return "lecturer/dashboard";
    }

    @GetMapping("/course/{id}/students")
    public String students(@PathVariable Long id, Authentication auth, Model model) {
        User lecturer = currentUser(auth);
        Course course = courseRepo.findById(id).orElseThrow();
        if (course.getLecturer() == null || !course.getLecturer().getId().equals(lecturer.getId())) {
            return "redirect:/lecturer/dashboard";
        }
        List<User> students = registrationService.getStudentsInCourse(course);
        model.addAttribute("lecturer", lecturer);
        model.addAttribute("course", course);
        model.addAttribute("students", students);
        return "lecturer/students";
    }

    @GetMapping("/timetable")
    public String timetable(Authentication auth, Model model) {
        User lecturer = currentUser(auth);
        List<Course> courses = courseRepo.findByLecturer(lecturer);

        Map<String, List<Map<String, String>>> byDay = new LinkedHashMap<>();
        for (String d : List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")) {
            byDay.put(d, new ArrayList<>());
        }

        for (Course c : courses) {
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

        model.addAttribute("lecturer", lecturer);
        model.addAttribute("timetable", byDay);
        model.addAttribute("courses", courses);
        return "lecturer/timetable";
    }
}
