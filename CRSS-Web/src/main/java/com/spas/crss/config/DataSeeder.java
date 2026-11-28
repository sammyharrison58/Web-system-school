package com.spas.crss.config;

import com.spas.crss.model.*;
import com.spas.crss.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    @SuppressWarnings("null")
    CommandLineRunner initDatabase(UserRepository userRepo,
                                   CourseRepository courseRepo,
                                   ScheduleRepository scheduleRepo,
                                   PasswordEncoder encoder) {
        return args -> {
            // Users
            User cod = new User("COD001", encoder.encode("cod123"),
                    "Dr. Jane Wambui", "jane.wambui@uni.ac.ke", User.Role.COD, "Computer Science");
            User lec1 = new User("LEC001", encoder.encode("lec123"),
                    "Prof. John Kamau", "john.kamau@uni.ac.ke", User.Role.LECTURER, "Computer Science");
            User lec2 = new User("LEC002", encoder.encode("lec123"),
                    "Dr. Mary Achieng", "mary.achieng@uni.ac.ke", User.Role.LECTURER, "Computer Science");
            User lec3 = new User("LEC003", encoder.encode("lec123"),
                    "Mr. Peter Ochieng", "peter.ochieng@uni.ac.ke", User.Role.LECTURER, "Computer Science");

            User stu1 = new User("STU001", encoder.encode("stu123"),
                    "Sammy Harrison Libendi", "sammy@student.uni.ac.ke", User.Role.STUDENT, "Computer Science");
            User stu2 = new User("STU002", encoder.encode("stu123"),
                    "Joseph Omondi Ougo", "joseph@student.uni.ac.ke", User.Role.STUDENT, "Computer Science");
            User stu3 = new User("STU003", encoder.encode("stu123"),
                    "Jackson Gitahi", "jackson@student.uni.ac.ke", User.Role.STUDENT, "Computer Science");
            User stu4 = new User("STU004", encoder.encode("stu123"),
                    "Derick Abade Okeyo", "derick@student.uni.ac.ke", User.Role.STUDENT, "Computer Science");
            User stu5 = new User("STU005", encoder.encode("stu123"),
                    "Linus Ayieko Omwoyo", "linus@student.uni.ac.ke", User.Role.STUDENT, "Computer Science");

            // Time Tabler
            User tt1 = new User("TT001", encoder.encode("tt123"),
                    "Ms. Grace Njeri", "grace.njeri@uni.ac.ke", User.Role.TIMETABLER, "Computer Science");

            userRepo.saveAll(List.of(cod, lec1, lec2, lec3, stu1, stu2, stu3, stu4, stu5, tt1));

            String sem = "2026/2027 Sem 1";

            Course c1 = new Course("CCS3201", "Software Engineering Principles", 3, 40, sem);
            c1.setPrerequisites(List.of("CCS3101"));
            c1.setLecturer(lec1);

            Course c2 = new Course("CCS3202", "Database Systems", 3, 35, sem);
            c2.setPrerequisites(List.of("CCS3101"));
            c2.setLecturer(lec2);

            Course c3 = new Course("CCS3203", "Operating Systems", 3, 30, sem);
            c3.setPrerequisites(List.of("CCS3102"));
            c3.setLecturer(lec1);

            Course c4 = new Course("CCS3101", "Data Structures & Algorithms", 3, 40, sem);
            c4.setLecturer(lec3);

            Course c5 = new Course("CCS3102", "Object Oriented Programming", 3, 45, sem);
            c5.setLecturer(lec2);

            Course c6 = new Course("CCS3301", "Computer Networks", 3, 30, sem);
            c6.setPrerequisites(List.of("CCS3101"));
            c6.setLecturer(lec3);

            Course c7 = new Course("CCS3302", "Web Application Development", 3, 35, sem);
            c7.setPrerequisites(List.of("CCS3102"));
            // unassigned on purpose

            Course c8 = new Course("MAT2101", "Discrete Mathematics", 3, 50, sem);
            // unassigned

            courseRepo.saveAll(List.of(c1, c2, c3, c4, c5, c6, c7, c8));

            // Pre-assign some schedules
            Schedule s1 = new Schedule("Monday", "08:00", "10:00", "Lab A");
            s1.setCourse(c1); c1.setSchedule(s1);

            Schedule s2 = new Schedule("Monday", "10:00", "12:00", "Room 101");
            s2.setCourse(c2); c2.setSchedule(s2);

            Schedule s3 = new Schedule("Tuesday", "08:00", "10:00", "Lab B");
            s3.setCourse(c3); c3.setSchedule(s3);

            Schedule s4 = new Schedule("Wednesday", "14:00", "16:00", "Hall C");
            s4.setCourse(c4); c4.setSchedule(s4);

            Schedule s5 = new Schedule("Thursday", "10:00", "12:00", "Room 102");
            s5.setCourse(c5); c5.setSchedule(s5);

            Schedule s6 = new Schedule("Friday", "08:00", "10:00", "Room 205");
            s6.setCourse(c6); c6.setSchedule(s6);

            scheduleRepo.saveAll(List.of(s1, s2, s3, s4, s5, s6));
            courseRepo.saveAll(List.of(c1, c2, c3, c4, c5, c6));
        };
    }
}
