# CRSS Web – Course Registration & Scheduling System

**Full-stack web application** for CCS 3201 Software Engineering Principles.

Built with:
- **Java 17** + **Spring Boot 3**
- **Spring Security** (role-based login)
- **Spring Data JPA** + **H2** in-memory database
- **Thymeleaf** templates
- **HTML5 / CSS3** modern responsive UI

---

## Group Members
| Name | Registration |
|------|--------------|
| Sammy Harrison Libendi | CT204/124346/25 |
| Joseph Omondi Ougo | CT204/125695/25 |
| Jackson Gitahi | CT204/124271/25 |
| Derick Abade Okeyo | CT204/124348/25 |
| Linus Ayieko Omwoyo | CT204/124352/25 |

---

## Features

### Student
- Login & personal dashboard
- View available courses with seats, lecturers, prerequisites
- Register for multiple courses (checks capacity, prerequisites, timetable clashes, credit limits)
- View weekly timetable
- Drop courses

### Lecturer
- View assigned courses
- View student lists per course
- View personal teaching timetable

### Time Tabler
- View master timetable (visible to all roles)
- Create, edit and clear schedule slots (day / time / room)
- Automatic room and lecturer clash detection

### Chairman of Department (CoD)
- Dashboard with statistics
- Add new courses
- Assign lecturers to courses
- Generate clash-free class schedule automatically
- View all enrolments
- Set student credit limits
- Assign or remove the **Time Tabler** role

---

## Requirements
- **Java 17** or later
- **Maven 3.6+**

---

## How to Run

### Option 1 – Maven (recommended)
```bash
cd CRSS-Web
mvn spring-boot:run
```

Then open: **http://localhost:8081**

### Option 2 – IntelliJ IDEA
1. File → Open → select the `CRSS-Web` folder
2. Wait for Maven to download dependencies
3. Run `CrssApplication.java`

### Option 3 – Visual Studio Code
1. Open the `CRSS-Web` folder as the workspace.
2. Open `CrssApplication.java` and click **Run** above `main`, or select **Run CRSS Web (Java 17)** in the Run and Debug panel and press **F5**.
3. VS Code builds with the Maven wrapper and opens the app at **http://localhost:8081**.

### Option 4 – Build JAR
```bash
mvn clean package
java -jar target/crss-web-1.0.0.jar
```

---

## Demo Accounts

| Role        | Username | Password |
|-------------|----------|----------|
| Student     | STU001   | stu123   |
| Student     | STU002   | stu123   |
| Lecturer    | LEC001   | lec123   |
| Lecturer    | LEC002   | lec123   |
| CoD         | COD001   | cod123   |
| Time Tabler | TT001    | tt123    |

---

## Suggested Demo Flow

1. **Login as COD001**
   - Go to Manage Courses → assign lecturers if needed
   - Go to **Staff / Time Tabler** → confirm TT001 is Time Tabler (or assign a lecturer)

2. **Login as TT001** (Time Tabler)
   - Open **Create / Edit Schedules**
   - Set or change day, time and room for any course
   - View **Master Timetable** – this is what everyone sees

3. **Login as STU001**
   - Register for courses → View personal timetable (uses the master schedule)

4. **Login as LEC001**
   - View teaching timetable and student lists

---

## Project Structure
```
CRSS-Web/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/spas/crss/
    │   ├── CrssApplication.java
    │   ├── config/          (Security + DataSeeder)
    │   ├── controller/      (Auth, Student, Lecturer, CoD)
    │   ├── model/           (User, Course, Registration, Schedule)
    │   ├── repository/      (JPA repositories)
    │   └── service/         (Registration + Schedule logic)
    └── resources/
        ├── application.properties
        ├── static/css/style.css
        └── templates/       (login + role dashboards)
```

---

## Notes
- Database is **in-memory (H2)** – data resets when the app stops.
- H2 console available at http://localhost:8081/h2-console  
  (JDBC URL: `jdbc:h2:mem:crssdb`, user: `sa`, password: empty)
- Schedule generator uses a greedy algorithm that respects room and lecturer availability.
