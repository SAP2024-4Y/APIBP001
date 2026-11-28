package com.university.api.config;

import com.university.api.model.*;
import com.university.api.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final FacultyRepository facultyRepo;
    private final CourseRepository courseRepo;
    private final StudentRepository studentRepo;
    private final CampusLocationRepository locationRepo;
    private final CourseScheduleRepository scheduleRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final GradeRepository gradeRepo;

    @Override
    public void run(String... args) {
        if (facultyRepo.count() > 0) {
            log.info("Database already seeded, skipping.");
            return;
        }
        log.info("Seeding database...");
        seedFaculty();
        seedLocations();
        seedCourses();
        seedStudents();
        seedSchedules();
        seedEnrollments();
        seedGrades();
        log.info("Seeding complete.");
    }

    // ── Entity references ────────────────────────────────────────────────────

    private Faculty f1, f2, f3, f4, f5;
    private CampusLocation l1, l2, l3, l4, l5;
    private Course cCS101, cCS201, cCS301, cCS401, cMATH101, cMATH201,
                   cPHYS101, cPHYS201, cENG101, cBIO101;
    private Student sEmma, sJames, sOlivia, sNoah, sAva,
                    sLiam, sSophia, sMason, sIsabella, sEthan;

    // ── Faculty ──────────────────────────────────────────────────────────────

    private void seedFaculty() {
        f1 = facultyRepo.save(faculty("Alice",  "Johnson", "alice.johnson@university.edu",  "Computer Science", "Professor",            FacultyStatus.ACTIVE));
        f2 = facultyRepo.save(faculty("Bob",    "Williams","bob.williams@university.edu",   "Mathematics",      "Associate Professor",  FacultyStatus.ACTIVE));
        f3 = facultyRepo.save(faculty("Carol",  "Davis",   "carol.davis@university.edu",    "Physics",          "Assistant Professor",  FacultyStatus.ACTIVE));
        f4 = facultyRepo.save(faculty("David",  "Miller",  "david.miller@university.edu",   "Engineering",      "Professor",            FacultyStatus.ACTIVE));
        f5 = facultyRepo.save(faculty("Eve",    "Wilson",  "eve.wilson@university.edu",     "Biology",          "Lecturer",             FacultyStatus.ACTIVE));
    }

    // ── Locations ────────────────────────────────────────────────────────────

    private void seedLocations() {
        l1 = locationRepo.save(location("Main Auditorium",   LocationType.AUDITORIUM, "Main Hall",           "101", 500, 18.5204, 73.8567, "1 University Ave, Pune"));
        l2 = locationRepo.save(location("CS Lab A",          LocationType.LAB,        "Tech Building",       "201",  40, 18.5212, 73.8580, "2 Tech Street, Pune"));
        l3 = locationRepo.save(location("Math Classroom 1",  LocationType.CLASSROOM,  "Science Block",       "301",  60, 18.5220, 73.8555, "3 Science Blvd, Pune"));
        l4 = locationRepo.save(location("Physics Lab",       LocationType.LAB,        "Physics Wing",        "101",  30, 18.5195, 73.8545, "4 Physics Lane, Pune"));
        l5 = locationRepo.save(location("Engineering Hall",  LocationType.CLASSROOM,  "Engineering Complex", "401",  80, 18.5230, 73.8590, "5 Engineer Road, Pune"));
    }

    // ── Courses ───────────────────────────────────────────────────────────────

    private void seedCourses() {
        cCS101   = courseRepo.save(course("CS101",    "Introduction to Programming",  "Fundamentals of programming using Java",          "Computer Science", CourseStatus.ACTIVE,   3, new BigDecimal("999.00"),  f1));
        cCS201   = courseRepo.save(course("CS201",    "Data Structures",              "Arrays, linked lists, trees, and graphs",          "Computer Science", CourseStatus.ACTIVE,   3, new BigDecimal("1099.00"), f1));
        cCS301   = courseRepo.save(course("CS301",    "Algorithms",                   "Algorithm design and complexity analysis",          "Computer Science", CourseStatus.ACTIVE,   3, new BigDecimal("1099.00"), f1));
        cMATH101 = courseRepo.save(course("MATH101",  "Calculus I",                   "Limits, derivatives, and integrals",               "Mathematics",      CourseStatus.ACTIVE,   4, new BigDecimal("799.00"),  f2));
        cMATH201 = courseRepo.save(course("MATH201",  "Linear Algebra",               "Vectors, matrices, and linear transformations",    "Mathematics",      CourseStatus.ACTIVE,   3, new BigDecimal("849.00"),  f2));
        cPHYS101 = courseRepo.save(course("PHYS101",  "Classical Mechanics",          "Newton's laws and kinematics",                     "Physics",          CourseStatus.ACTIVE,   4, new BigDecimal("899.00"),  f3));
        cPHYS201 = courseRepo.save(course("PHYS201",  "Electromagnetism",             "Electric and magnetic fields",                     "Physics",          CourseStatus.ACTIVE,   4, new BigDecimal("949.00"),  f3));
        cENG101  = courseRepo.save(course("ENG101",   "Introduction to Engineering",  "Engineering principles and design",                "Engineering",      CourseStatus.ACTIVE,   3, new BigDecimal("1049.00"), f4));
        cBIO101  = courseRepo.save(course("BIO101",   "Cell Biology",                 "Structure and function of cells",                  "Biology",          CourseStatus.ACTIVE,   3, new BigDecimal("799.00"),  f5));
        cCS401   = courseRepo.save(course("CS401",    "Machine Learning",             "Supervised and unsupervised learning",             "Computer Science", CourseStatus.ACTIVE,   3, new BigDecimal("1199.00"), f1));
    }

    // ── Students ──────────────────────────────────────────────────────────────

    private void seedStudents() {
        sEmma     = studentRepo.save(student("Emma",     "Brown",    "emma.brown@student.edu",     StudentStatus.ACTIVE,   "Computer Science", 2023));
        sJames    = studentRepo.save(student("James",    "Taylor",   "james.taylor@student.edu",   StudentStatus.ACTIVE,   "Mathematics",      2022));
        sOlivia   = studentRepo.save(student("Olivia",   "Anderson", "olivia.anderson@student.edu",StudentStatus.ACTIVE,   "Physics",          2023));
        sNoah     = studentRepo.save(student("Noah",     "Thomas",   "noah.thomas@student.edu",    StudentStatus.ACTIVE,   "Engineering",      2021));
        sAva      = studentRepo.save(student("Ava",      "Jackson",  "ava.jackson@student.edu",    StudentStatus.ACTIVE,   "Biology",          2024));
        sLiam     = studentRepo.save(student("Liam",     "White",    "liam.white@student.edu",     StudentStatus.ACTIVE,   "Computer Science", 2022));
        sSophia   = studentRepo.save(student("Sophia",   "Harris",   "sophia.harris@student.edu",  StudentStatus.INACTIVE, "Mathematics",      2020));
        sMason    = studentRepo.save(student("Mason",    "Martin",   "mason.martin@student.edu",   StudentStatus.ACTIVE,   "Computer Science", 2023));
        sIsabella = studentRepo.save(student("Isabella", "Garcia",   "isabella.garcia@student.edu",StudentStatus.ACTIVE,   "Physics",          2024));
        sEthan    = studentRepo.save(student("Ethan",    "Martinez", "ethan.martinez@student.edu", StudentStatus.ACTIVE,   "Engineering",      2022));
    }

    // ── Schedules ─────────────────────────────────────────────────────────────

    private void seedSchedules() {
        LocalDateTime base = LocalDateTime.of(2025, 2, 10, 9, 0);

        scheduleRepo.save(schedule(cCS101,   l2, base,                         base.plusHours(2),                        ScheduleStatus.COMPLETED));
        scheduleRepo.save(schedule(cCS201,   l2, base.plusDays(2),             base.plusDays(2).plusHours(2),            ScheduleStatus.COMPLETED));
        scheduleRepo.save(schedule(cCS301,   l5, base.plusDays(4),             base.plusDays(4).plusHours(2),            ScheduleStatus.SCHEDULED));
        scheduleRepo.save(schedule(cMATH101, l3, base.plusHours(3),            base.plusHours(5),                        ScheduleStatus.COMPLETED));
        scheduleRepo.save(schedule(cMATH201, l3, base.plusDays(2).plusHours(3),base.plusDays(2).plusHours(5),            ScheduleStatus.SCHEDULED));
        scheduleRepo.save(schedule(cPHYS101, l4, base.plusDays(1),             base.plusDays(1).plusHours(2),            ScheduleStatus.COMPLETED));
        scheduleRepo.save(schedule(cPHYS201, l4, base.plusDays(3),             base.plusDays(3).plusHours(2),            ScheduleStatus.SCHEDULED));
        scheduleRepo.save(schedule(cENG101,  l5, base.plusDays(1).plusHours(3),base.plusDays(1).plusHours(5),            ScheduleStatus.COMPLETED));
        scheduleRepo.save(schedule(cBIO101,  l3, base.plusDays(4).plusHours(3),base.plusDays(4).plusHours(5),            ScheduleStatus.SCHEDULED));
        scheduleRepo.save(schedule(cCS401,   l2, base.plusDays(3).plusHours(3),base.plusDays(3).plusHours(5),            ScheduleStatus.SCHEDULED));
    }

    // ── Enrollments ───────────────────────────────────────────────────────────
    //
    // Design:
    //   - Each active student is enrolled in 2–3 courses relevant to their major
    //   - Older students (enrolled 2021–2022) have COMPLETED enrollments
    //   - Sophia (INACTIVE) has one DROPPED enrollment
    //   - A few cross-major electives to show diversity

    private Enrollment eEmmaCS101, eEmmaCS201, eEmmaCS401,
                       eJamesMATH101, eJamesMATH201,
                       eOliviaPHYS101, eOliviaPHYS201,
                       eNoahENG101, eNoahCS101,
                       eAvaBI0101,
                       eLiamCS101, eLiamCS201, eLiamCS301,
                       eSophiaMATH101,
                       eMasonCS101, eMasonCS401,
                       sIsabellaPHYS101,
                       eEthanENG101, eEthanMATH101;

    private void seedEnrollments() {
        // Emma — CS major, 2023, currently taking CS201 + elective CS401
        eEmmaCS101  = enrollmentRepo.save(enrollment(sEmma,     cCS101,   EnrollmentStatus.COMPLETED));
        eEmmaCS201  = enrollmentRepo.save(enrollment(sEmma,     cCS201,   EnrollmentStatus.ENROLLED));
        eEmmaCS401  = enrollmentRepo.save(enrollment(sEmma,     cCS401,   EnrollmentStatus.ENROLLED));

        // James — Math major, 2022
        eJamesMATH101 = enrollmentRepo.save(enrollment(sJames,  cMATH101, EnrollmentStatus.COMPLETED));
        eJamesMATH201 = enrollmentRepo.save(enrollment(sJames,  cMATH201, EnrollmentStatus.ENROLLED));

        // Olivia — Physics major, 2023
        eOliviaPHYS101 = enrollmentRepo.save(enrollment(sOlivia, cPHYS101, EnrollmentStatus.COMPLETED));
        eOliviaPHYS201 = enrollmentRepo.save(enrollment(sOlivia, cPHYS201, EnrollmentStatus.ENROLLED));

        // Noah — Engineering major, 2021 (older student — more completed)
        eNoahENG101 = enrollmentRepo.save(enrollment(sNoah,     cENG101,  EnrollmentStatus.COMPLETED));
        eNoahCS101  = enrollmentRepo.save(enrollment(sNoah,     cCS101,   EnrollmentStatus.COMPLETED));

        // Ava — Biology major, 2024 (new student — just enrolled)
        eAvaBI0101  = enrollmentRepo.save(enrollment(sAva,      cBIO101,  EnrollmentStatus.ENROLLED));

        // Liam — CS major, 2022 (progressing through CS track)
        eLiamCS101  = enrollmentRepo.save(enrollment(sLiam,     cCS101,   EnrollmentStatus.COMPLETED));
        eLiamCS201  = enrollmentRepo.save(enrollment(sLiam,     cCS201,   EnrollmentStatus.COMPLETED));
        eLiamCS301  = enrollmentRepo.save(enrollment(sLiam,     cCS301,   EnrollmentStatus.ENROLLED));

        // Sophia — INACTIVE student, dropped her only enrollment
        eSophiaMATH101 = enrollmentRepo.save(enrollment(sSophia, cMATH101, EnrollmentStatus.DROPPED));

        // Mason — CS major, 2023
        eMasonCS101 = enrollmentRepo.save(enrollment(sMason,    cCS101,   EnrollmentStatus.COMPLETED));
        eMasonCS401 = enrollmentRepo.save(enrollment(sMason,    cCS401,   EnrollmentStatus.ENROLLED));

        // Isabella — Physics major, 2024 (just started)
        sIsabellaPHYS101 = enrollmentRepo.save(enrollment(sIsabella, cPHYS101, EnrollmentStatus.ENROLLED));

        // Ethan — Engineering major, 2022
        eEthanENG101   = enrollmentRepo.save(enrollment(sEthan, cENG101,  EnrollmentStatus.COMPLETED));
        eEthanMATH101  = enrollmentRepo.save(enrollment(sEthan, cMATH101, EnrollmentStatus.COMPLETED));
    }

    // ── Grades ────────────────────────────────────────────────────────────────
    //
    // Only COMPLETED enrollments get grades.

    private void seedGrades() {
        // Emma
        gradeRepo.save(grade(eEmmaCS101,    LetterGrade.A,       "Excellent grasp of fundamentals"));

        // James
        gradeRepo.save(grade(eJamesMATH101, LetterGrade.A_MINUS, "Strong analytical skills"));
        gradeRepo.save(grade(eJamesMATH201, LetterGrade.B_PLUS,  null));  // still enrolled but graded early

        // Olivia
        gradeRepo.save(grade(eOliviaPHYS101,LetterGrade.A_PLUS,  "Outstanding lab work"));

        // Noah
        gradeRepo.save(grade(eNoahENG101,   LetterGrade.B,       null));
        gradeRepo.save(grade(eNoahCS101,    LetterGrade.B_PLUS,  "Good cross-discipline effort"));

        // Liam
        gradeRepo.save(grade(eLiamCS101,    LetterGrade.A,       null));
        gradeRepo.save(grade(eLiamCS201,    LetterGrade.A_MINUS, "Strong data structures knowledge"));

        // Mason
        gradeRepo.save(grade(eMasonCS101,   LetterGrade.B_PLUS,  null));

        // Ethan
        gradeRepo.save(grade(eEthanENG101,  LetterGrade.A_MINUS, null));
        gradeRepo.save(grade(eEthanMATH101, LetterGrade.B,       "Solid quantitative foundation"));
    }

    // ── Builders ──────────────────────────────────────────────────────────────

    private Faculty faculty(String first, String last, String email, String dept, String title, FacultyStatus status) {
        Faculty f = new Faculty();
        f.setFirstName(first); f.setLastName(last); f.setEmail(email);
        f.setDepartment(dept); f.setTitle(title); f.setStatus(status);
        return f;
    }

    private CampusLocation location(String name, LocationType type, String building, String room,
                                    int capacity, double lat, double lon, String address) {
        CampusLocation l = new CampusLocation();
        l.setName(name); l.setType(type); l.setBuilding(building); l.setRoom(room);
        l.setCapacity(capacity); l.setLatitude(lat); l.setLongitude(lon); l.setAddress(address);
        return l;
    }

    private Course course(String code, String title, String desc, String category, CourseStatus status,
                          int credits, BigDecimal price, Faculty instructor) {
        Course c = new Course();
        c.setCode(code); c.setTitle(title); c.setDescription(desc); c.setCategory(category);
        c.setStatus(status); c.setCredits(credits); c.setPrice(price); c.setInstructor(instructor);
        return c;
    }

    private Student student(String first, String last, String email, StudentStatus status, String major, int year) {
        Student s = new Student();
        s.setFirstName(first); s.setLastName(last); s.setEmail(email);
        s.setStatus(status); s.setMajor(major); s.setEnrollmentYear(year);
        return s;
    }

    private CourseSchedule schedule(Course course, CampusLocation location,
                                    LocalDateTime start, LocalDateTime end, ScheduleStatus status) {
        CourseSchedule s = new CourseSchedule();
        s.setCourse(course); s.setLocation(location);
        s.setStartTime(start); s.setEndTime(end); s.setStatus(status);
        return s;
    }

    private Enrollment enrollment(Student student, Course course, EnrollmentStatus status) {
        Enrollment e = new Enrollment();
        e.setStudent(student); e.setCourse(course); e.setStatus(status);
        return e;
    }

    private Grade grade(Enrollment enrollment, LetterGrade letterGrade, String remarks) {
        Grade g = new Grade();
        g.setEnrollment(enrollment);
        g.setLetterGrade(letterGrade);
        g.setGpaPoints(letterGrade.getGpaPoints());
        g.setRemarks(remarks);
        return g;
    }
}
