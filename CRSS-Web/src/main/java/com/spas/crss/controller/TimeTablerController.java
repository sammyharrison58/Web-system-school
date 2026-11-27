package com.spas.crss.controller;

import com.spas.crss.model.*;
import com.spas.crss.repository.CourseRepository;
import com.spas.crss.repository.ScheduleRepository;
import com.spas.crss.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/timetabler")
public class TimeTablerController {

    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final ScheduleRepository scheduleRepo;
    private static final String SEMESTER = "2026/2027 Sem 1";

    private final List<String> DAYS = List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday");
    private final List<String> START_TIMES = List.of("08:00", "10:00", "12:00", "14:00", "16:00");
    private final List<String> END_TIMES = List.of("10:00", "12:00", "14:00", "16:00", "18:00");
    private final List<String> ROOMS = List.of("Lab A", "Lab B", "Room 101", "Room 102", "Hall C", "Room 205", "Room 301", "Auditorium");

    public TimeTablerController(UserRepository userRepo, CourseRepository courseRepo,
                                ScheduleRepository scheduleRepo) {
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.scheduleRepo = scheduleRepo;
    }

    private User currentUser(Authentication auth) {
        return userRepo.findByUsername(auth.getName()).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User tt = currentUser(auth);
        List<Course> courses = courseRepo.findBySemester(SEMESTER);
        long scheduled = courses.stream().filter(c -> c.getSchedule() != null).count();
        long unscheduled = courses.size() - scheduled;

        model.addAttribute("timetabler", tt);
        model.addAttribute("courseCount", courses.size());
        model.addAttribute("scheduledCount", scheduled);
        model.addAttribute("unscheduledCount", unscheduled);
        model.addAttribute("semester", SEMESTER);
        return "timetabler/dashboard";
    }

    @GetMapping("/master")
    public String masterTimetable(Authentication auth, Model model) {
        User tt = currentUser(auth);
        List<Course> courses = courseRepo.findBySemester(SEMESTER);

        Map<String, List<Map<String, String>>> byDay = new LinkedHashMap<>();
        for (String d : DAYS) {
            byDay.put(d, new ArrayList<>());
        }

        for (Course c : courses) {
            Schedule s = c.getSchedule();
            if (s != null) {
                Map<String, String> entry = new LinkedHashMap<>();
                entry.put("time", s.getStartTime() + "–" + s.getEndTime());
                entry.put("code", c.getCourseCode());
                entry.put("title", c.getTitle());
                entry.put("room", s.getRoom());
                entry.put("lecturer", c.getLecturer() != null ? c.getLecturer().getFullName() : "—");
                entry.put("courseId", String.valueOf(c.getId()));
                byDay.get(s.getDay()).add(entry);
            }
        }

        // Sort slots by time within each day
        for (List<Map<String, String>> slots : byDay.values()) {
            slots.sort(Comparator.comparing(m -> m.get("time")));
        }

        model.addAttribute("timetabler", tt);
        model.addAttribute("timetable", byDay);
        model.addAttribute("semester", SEMESTER);
        return "timetabler/master";
    }

    @GetMapping("/edit")
    public String editSchedules(Authentication auth, Model model) {
        User tt = currentUser(auth);
        List<Course> courses = courseRepo.findBySemester(SEMESTER);

        model.addAttribute("timetabler", tt);
        model.addAttribute("courses", courses);
        model.addAttribute("days", DAYS);
        model.addAttribute("startTimes", START_TIMES);
        model.addAttribute("endTimes", END_TIMES);
        model.addAttribute("rooms", ROOMS);
        model.addAttribute("semester", SEMESTER);
        return "timetabler/edit";
    }

    @PostMapping("/schedule/save")
    public String saveSchedule(@RequestParam Long courseId,
                               @RequestParam String day,
                               @RequestParam String startTime,
                               @RequestParam String endTime,
                               @RequestParam String room,
                               RedirectAttributes ra) {
        Course course = courseRepo.findById(courseId).orElse(null);
        if (course == null) {
            ra.addFlashAttribute("error", "Course not found.");
            return "redirect:/timetabler/edit";
        }

        // Basic validation: end after start
        if (toMinutes(endTime) <= toMinutes(startTime)) {
            ra.addFlashAttribute("error", "End time must be after start time.");
            return "redirect:/timetabler/edit";
        }

        // Check room clash
        for (Course other : courseRepo.findBySemester(SEMESTER)) {
            if (other.getId().equals(courseId)) continue;
            Schedule os = other.getSchedule();
            if (os == null) continue;
            if (os.getDay().equals(day) && os.getRoom().equals(room)
                    && timesOverlap(os.getStartTime(), os.getEndTime(), startTime, endTime)) {
                ra.addFlashAttribute("error",
                        "Room clash: " + room + " is already used by " + other.getCourseCode() +
                                " on " + day + " " + os.getStartTime() + "–" + os.getEndTime());
                return "redirect:/timetabler/edit";
            }
        }

        // Check lecturer clash
        if (course.getLecturer() != null) {
            for (Course other : courseRepo.findBySemester(SEMESTER)) {
                if (other.getId().equals(courseId)) continue;
                if (other.getLecturer() == null) continue;
                if (!other.getLecturer().getId().equals(course.getLecturer().getId())) continue;
                Schedule os = other.getSchedule();
                if (os == null) continue;
                if (os.getDay().equals(day)
                        && timesOverlap(os.getStartTime(), os.getEndTime(), startTime, endTime)) {
                    ra.addFlashAttribute("error",
                            "Lecturer clash: " + course.getLecturer().getFullName() +
                                    " already teaches " + other.getCourseCode() +
                                    " on " + day + " " + os.getStartTime() + "–" + os.getEndTime());
                    return "redirect:/timetabler/edit";
                }
            }
        }

        Schedule schedule = course.getSchedule();
        if (schedule == null) {
            schedule = new Schedule(day, startTime, endTime, room);
            schedule.setCourse(course);
            course.setSchedule(schedule);
        } else {
            schedule.setDay(day);
            schedule.setStartTime(startTime);
            schedule.setEndTime(endTime);
            schedule.setRoom(room);
        }
        scheduleRepo.save(schedule);
        courseRepo.save(course);

        ra.addFlashAttribute("success",
                "Schedule saved for " + course.getCourseCode() + ": " +
                        day + " " + startTime + "–" + endTime + " @ " + room);
        return "redirect:/timetabler/edit";
    }

    @PostMapping("/schedule/clear")
    public String clearSchedule(@RequestParam Long courseId, RedirectAttributes ra) {
        Course course = courseRepo.findById(courseId).orElse(null);
        if (course == null || course.getSchedule() == null) {
            ra.addFlashAttribute("error", "No schedule to clear.");
            return "redirect:/timetabler/edit";
        }
        Schedule s = course.getSchedule();
        course.setSchedule(null);
        courseRepo.save(course);
        scheduleRepo.delete(s);
        ra.addFlashAttribute("success", "Schedule cleared for " + course.getCourseCode());
        return "redirect:/timetabler/edit";
    }

    private int toMinutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    private boolean timesOverlap(String s1, String e1, String s2, String e2) {
        return toMinutes(s1) < toMinutes(e2) && toMinutes(s2) < toMinutes(e1);
    }
}
