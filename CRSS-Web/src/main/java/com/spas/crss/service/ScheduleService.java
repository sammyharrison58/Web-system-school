package com.spas.crss.service;

import com.spas.crss.model.Course;
import com.spas.crss.model.Schedule;
import com.spas.crss.model.User;
import com.spas.crss.repository.CourseRepository;
import com.spas.crss.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ScheduleService {

    private final CourseRepository courseRepo;
    private final ScheduleRepository scheduleRepo;

    private final List<String> DAYS = List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday");
    private final List<String[]> SLOTS = List.of(
            new String[]{"08:00", "10:00"},
            new String[]{"10:00", "12:00"},
            new String[]{"12:00", "14:00"},
            new String[]{"14:00", "16:00"},
            new String[]{"16:00", "18:00"}
    );
    private final List<String> ROOMS = List.of("Lab A", "Lab B", "Room 101", "Room 102", "Hall C", "Room 205");

    public ScheduleService(CourseRepository courseRepo, ScheduleRepository scheduleRepo) {
        this.courseRepo = courseRepo;
        this.scheduleRepo = scheduleRepo;
    }

    @Transactional
    public String generateSchedule(String semester) {
        List<Course> toSchedule = courseRepo.findBySemester(semester).stream()
                .filter(c -> c.getSchedule() == null)
                .toList();

        if (toSchedule.isEmpty()) {
            return "All courses already have schedules.";
        }

        for (Course c : toSchedule) {
            if (c.getLecturer() == null) {
                return "Error: Course " + c.getCourseCode() + " has no lecturer. Assign lecturers first.";
            }
        }

        Set<String> roomBusy = new HashSet<>();
        Set<String> lecturerBusy = new HashSet<>();

        // Existing schedules
        for (Course c : courseRepo.findBySemester(semester)) {
            if (c.getSchedule() != null) {
                Schedule s = c.getSchedule();
                roomBusy.add(s.getDay() + "|" + s.getStartTime() + "|" + s.getRoom());
                if (c.getLecturer() != null) {
                    lecturerBusy.add(c.getLecturer().getId() + "|" + s.getDay() + "|" + s.getStartTime());
                }
            }
        }

        List<String> conflicts = new ArrayList<>();
        int success = 0;

        for (Course course : toSchedule) {
            boolean assigned = false;
            User lec = course.getLecturer();

            outer:
            for (String day : DAYS) {
                for (String[] slot : SLOTS) {
                    for (String room : ROOMS) {
                        String roomKey = day + "|" + slot[0] + "|" + room;
                        String lecKey = lec.getId() + "|" + day + "|" + slot[0];

                        if (!roomBusy.contains(roomKey) && !lecturerBusy.contains(lecKey)) {
                            Schedule sch = new Schedule(day, slot[0], slot[1], room);
                            sch.setCourse(course);
                            course.setSchedule(sch);
                            scheduleRepo.save(sch);
                            courseRepo.save(course);

                            roomBusy.add(roomKey);
                            lecturerBusy.add(lecKey);
                            success++;
                            assigned = true;
                            break outer;
                        }
                    }
                }
            }
            if (!assigned) {
                conflicts.add(course.getCourseCode() + " (Lecturer: " + lec.getFullName() + ")");
            }
        }

        if (!conflicts.isEmpty()) {
            return "Partial success. Scheduled " + success + " courses.\nCould not schedule: " +
                    String.join(", ", conflicts);
        }
        return "Successfully generated clash-free schedule for " + success + " courses.";
    }
}
