package com.alumniconnect.config;

import com.alumniconnect.entity.*;
import com.alumniconnect.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final AlumniProfileRepository alumniProfileRepository;
    private final JobPostingRepository jobPostingRepository;
    private final PostRepository postRepository;
    private final DiscussionRepository discussionRepository;
    private final PasswordEncoder passwordEncoder;
    private final String defaultSeedPassword;

    public DataInitializer(UserRepository userRepository,
                           StudentProfileRepository studentProfileRepository,
                           AlumniProfileRepository alumniProfileRepository,
                           JobPostingRepository jobPostingRepository,
                           PostRepository postRepository,
                           DiscussionRepository discussionRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.default-password:}") String defaultSeedPassword) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.alumniProfileRepository = alumniProfileRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.postRepository = postRepository;
        this.discussionRepository = discussionRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultSeedPassword = defaultSeedPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        if (defaultSeedPassword == null || defaultSeedPassword.isBlank()) {
            log.info("Skipping sample data seeding because SEED_DEFAULT_PASSWORD is not set.");
            return;
        }

        String encoded = passwordEncoder.encode(defaultSeedPassword);

        User admin = createUser("Dr. Rajesh Sharma", "admin@alumniconnect.edu", encoded,
                Role.ADMIN, "Administration", 2005, AlumniVerificationStatus.NOT_APPLICABLE);

        User alumni1 = createUser("Ananya Verma", "ananya.verma@alumni.edu", encoded,
                Role.ALUMNI, "Computer Science", 2019, AlumniVerificationStatus.VERIFIED);
        AlumniProfile ap1 = new AlumniProfile();
        ap1.setUser(alumni1);
        ap1.setInstitution("National Institute of Technology");
        ap1.setCurrentCompany("Google");
        ap1.setCurrentDesignation("Senior Software Engineer");
        ap1.setIndustry("Cloud & Distributed Systems");
        ap1.setLocation("Bengaluru, India");
        ap1.setSkills("Java, Spring Boot, Kubernetes, Distributed Systems, System Design");
        ap1.setPreviousEmployment("Software Engineer at Amazon (2019-2022)");
        ap1.setProfessionalExperience("6+ years building large-scale backend services and mentoring university graduates.");
        ap1.setBio("Passionate about distributed systems, Java performance tuning, and helping students land their first tech roles.");
        ap1.setLinkedinUrl("https://www.linkedin.com/in/ananya-verma-example");
        ap1.setAvailableForMentorship(true);
        ap1.setMentorshipTopics("Backend Engineering, System Design, Interview Prep");
        alumniProfileRepository.save(ap1);

        User alumni2 = createUser("Vikram Nair", "vikram.nair@alumni.edu", encoded,
                Role.ALUMNI, "Electronics & Communication", 2017, AlumniVerificationStatus.PENDING);
        AlumniProfile ap2 = new AlumniProfile();
        ap2.setUser(alumni2);
        ap2.setInstitution("National Institute of Technology");
        ap2.setCurrentCompany("Microsoft");
        ap2.setCurrentDesignation("Principal Product Manager");
        ap2.setIndustry("Enterprise Software & AI");
        ap2.setLocation("Hyderabad, India");
        ap2.setSkills("Product Strategy, Cloud Architecture, Data Analytics, Leadership");
        ap2.setBio("Helping engineers transition into product management and enterprise AI.");
        ap2.setAvailableForMentorship(true);
        ap2.setMentorshipTopics("Product Management, Career Transitions");
        alumniProfileRepository.save(ap2);

        User student1 = createUser("Aarav Patel", "aarav.patel@student.edu", encoded,
                Role.STUDENT, "Computer Science", 2026, AlumniVerificationStatus.NOT_APPLICABLE);
        StudentProfile sp1 = new StudentProfile();
        sp1.setUser(student1);
        sp1.setInstitution("National Institute of Technology");
        sp1.setCurrentAcademicYear("3rd Year");
        sp1.setCourse("B.Tech Computer Science & Engineering");
        sp1.setLocation("Hyderabad, India");
        sp1.setSkills("Java, JavaFX, Spring Boot, MySQL, Data Structures");
        sp1.setTechnicalInterests("Backend Development, Cloud Computing, Distributed Databases");
        sp1.setCareerInterests("Software Engineering Internships, Backend Engineer Roles");
        sp1.setBio("Undergraduate CS student building full-stack Java applications and preparing for software engineering internships.");
        studentProfileRepository.save(sp1);

        JobPosting job1 = new JobPosting();
        job1.setPostedBy(alumni1);
        job1.setJobTitle("Software Engineer Intern (Java & Backend)");
        job1.setCompanyName("Google");
        job1.setLocation("Bengaluru, India");
        job1.setEmploymentType(EmploymentType.INTERNSHIP);
        job1.setRequiredSkills("Java 21, Spring Boot, SQL, REST APIs, Data Structures");
        job1.setApplicationDeadline(LocalDate.now().plusDays(45));
        job1.setContactInfo("careers-referral@alumniconnect.edu");
        job1.setJobDescription("Summer internship opportunity working with backend platform teams on scalable Java microservices.");
        job1.setStatus(JobStatus.ACTIVE);
        jobPostingRepository.save(job1);

        JobPosting job2 = new JobPosting();
        job2.setPostedBy(alumni2);
        job2.setJobTitle("Associate Product Analyst");
        job2.setCompanyName("Microsoft");
        job2.setLocation("Hyderabad, India");
        job2.setEmploymentType(EmploymentType.FULL_TIME);
        job2.setRequiredSkills("SQL, Product Analytics, Communication, Problem Solving");
        job2.setApplicationDeadline(LocalDate.now().plusDays(30));
        job2.setContactInfo("vikram.nair@alumni.edu");
        job2.setJobDescription("Entry-level full-time role partnering with engineering and UX teams to measure product impact.");
        job2.setStatus(JobStatus.ACTIVE);
        jobPostingRepository.save(job2);

        Post post1 = new Post();
        post1.setAuthor(alumni1);
        post1.setCategory(PostCategory.MENTORSHIP);
        post1.setTitle("Spring 2026 Backend Engineering Mentorship Hours");
        post1.setContent("I am opening 1-on-1 mentorship slots for final and pre-final year students interested in Java, Spring Boot, and system design interviews. Send a connection request with your goals!");
        post1.setModerationStatus(ModerationStatus.VISIBLE);
        postRepository.save(post1);

        Discussion d1 = new Discussion();
        d1.setAuthor(student1);
        d1.setCategory(DiscussionCategory.PLACEMENT_PREPARATION);
        d1.setTitle("How to prepare for Java Backend & System Design rounds as a 3rd-year student?");
        d1.setContent("Looking for advice from alumni on balancing DSA practice with building real-world Spring Boot + MySQL projects before campus placements.");
        d1.setModerationStatus(ModerationStatus.VISIBLE);
        discussionRepository.save(d1);

        log.info("Seeded initial AlumniConnect records (admin={}, alumni={}, student={}).",
                admin.getEmail(), alumni1.getEmail(), student1.getEmail());
    }

    private User createUser(String fullName,
                            String email,
                            String encodedPassword,
                            Role role,
                            String department,
                            int graduationYear,
                            AlumniVerificationStatus verificationStatus) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(encodedPassword);
        user.setRole(role);
        user.setDepartment(department);
        user.setGraduationYear(graduationYear);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setAlumniVerificationStatus(verificationStatus);
        return userRepository.save(user);
    }
}
