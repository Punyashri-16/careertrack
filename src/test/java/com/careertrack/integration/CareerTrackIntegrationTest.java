package com.careertrack.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.careertrack.dto.RegisterRequest;
import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.AptitudeQuestion;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.Resume;
import com.careertrack.entity.Skill;
import com.careertrack.entity.User;
import com.careertrack.repository.AptitudeQuestionRepository;
import com.careertrack.repository.InterviewQuestionRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.QuizAttemptRepository;
import com.careertrack.repository.ResumeRepository;
import com.careertrack.repository.SkillRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.security.CustomUserDetails;
import com.careertrack.service.UserService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CareerTrackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private AptitudeQuestionRepository aptitudeQuestionRepository;

    @Autowired
    private InterviewQuestionRepository interviewQuestionRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    private User studentA;
    private User studentB;

    @BeforeEach
    void setUpUsers() {
        studentA = createStudent("Alice Student", "alice@test.edu");
        studentB = createStudent("Bob Student", "bob@test.edu");
    }

    private User createStudent(String name, String email) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            RegisterRequest req = new RegisterRequest();
            req.setFullName(name);
            req.setEmail(email);
            req.setPassword("Password123");
            req.setConfirmPassword("Password123");
            req.setCollege("Engineering College");
            req.setDegreeBranch("B.E. CSE");
            req.setGraduationYear(2027);
            return userService.registerStudent(req);
        });
    }

    @Test
    void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void registrationAndFormLoginWorkEndToEnd() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Priya Nair")
                        .param("email", "priya.nair@college.edu")
                        .param("password", "StrongPass1")
                        .param("confirmPassword", "StrongPass1")
                        .param("college", "IIIT")
                        .param("degreeBranch", "B.Tech CSE")
                        .param("graduationYear", "2027"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        mockMvc.perform(formLogin("/login")
                        .userParameter("email")
                        .user("priya.nair@college.edu")
                        .password("StrongPass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void jobApplicationCrudAndOwnershipIsolation() throws Exception {
        CustomUserDetails principalA = new CustomUserDetails(studentA);
        CustomUserDetails principalB = new CustomUserDetails(studentB);

        // Student A creates a job application
        mockMvc.perform(post("/jobs")
                        .with(user(principalA))
                        .with(csrf())
                        .param("companyName", "Acme Tech")
                        .param("jobRole", "Java Backend Intern")
                        .param("jobType", "INTERNSHIP")
                        .param("status", "APPLIED")
                        .param("applicationDate", "2026-11-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/jobs"));

        List<JobApplication> aliceJobs = jobApplicationRepository.findByUserId(
                studentA.getId(), org.springframework.data.domain.Sort.unsorted());
        assertThat(aliceJobs).hasSize(1);
        Long jobId = aliceJobs.get(0).getId();

        // Student A can view and edit own job
        mockMvc.perform(get("/jobs/" + jobId + "/edit").with(user(principalA)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Acme Tech")));

        // Student B CANNOT edit or delete Student A's job
        mockMvc.perform(get("/jobs/" + jobId + "/edit").with(user(principalB)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/jobs/" + jobId + "/delete")
                        .with(user(principalB))
                        .with(csrf()))
                .andExpect(status().isNotFound());

        assertThat(jobApplicationRepository.findById(jobId)).isPresent();
    }

    @Test
    void skillTrackerCrudAndValidation() throws Exception {
        CustomUserDetails principalA = new CustomUserDetails(studentA);

        mockMvc.perform(post("/skills")
                        .with(user(principalA))
                        .with(csrf())
                        .param("name", "Spring Boot")
                        .param("category", "FRAMEWORKS")
                        .param("proficiencyLevel", "INTERMEDIATE")
                        .param("targetProficiency", "ADVANCED")
                        .param("learningStatus", "IN_PROGRESS")
                        .param("progressPercentage", "75"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/skills"));

        List<Skill> skills = skillRepository.findByUserIdOrderByUpdatedAtDesc(studentA.getId());
        assertThat(skills).hasSize(1);
        assertThat(skills.get(0).getProgressPercentage()).isEqualTo(75);
    }

    @Test
    void aptitudeQuizDoesNotLeakAnswersAndGradesOnSubmit() throws Exception {
        CustomUserDetails principalA = new CustomUserDetails(studentA);

        // Ensure quiz page hides correctOption / explanation text
        List<AptitudeQuestion> quantQuestions = aptitudeQuestionRepository
                .findByCategoryOrderByIdAsc(AptitudeCategory.QUANTITATIVE);
        assertThat(quantQuestions.size()).isGreaterThanOrEqualTo(10);

        mockMvc.perform(get("/aptitude/quiz")
                        .param("category", "QUANTITATIVE")
                        .with(user(principalA)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("correctOption"))))
                .andExpect(content().string(not(containsString(quantQuestions.get(0).getExplanation()))));

        AptitudeQuestion first = quantQuestions.get(0);
        mockMvc.perform(post("/aptitude/submit")
                        .with(user(principalA))
                        .with(csrf())
                        .param("category", "QUANTITATIVE")
                        .param("questionIds", String.valueOf(first.getId()))
                        .param("selectedAnswers[" + first.getId() + "]", first.getCorrectOption())
                        .param("timeTakenSeconds", "42"))
                .andExpect(status().is3xxRedirection());

        assertThat(quizAttemptRepository.countByUserId(studentA.getId())).isEqualTo(1);
    }

    @Test
    void resumeUploadDownloadAndCrossUserProtection() throws Exception {
        CustomUserDetails principalA = new CustomUserDetails(studentA);
        CustomUserDetails principalB = new CustomUserDetails(studentB);

        byte[] pdfContent = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile validPdf = new MockMultipartFile(
                "file", "alice_cv.pdf", "application/pdf", pdfContent);

        mockMvc.perform(multipart("/resumes/upload")
                        .file(validPdf)
                        .param("label", "Java Developer")
                        .param("makePrimary", "true")
                        .with(user(principalA))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/resumes"));

        List<Resume> resumes = resumeRepository.findByUserIdOrderByPrimaryResumeDescUploadedAtDesc(studentA.getId());
        assertThat(resumes).hasSize(1);
        Long resumeId = resumes.get(0).getId();

        // Student A downloads own resume
        mockMvc.perform(get("/resumes/" + resumeId + "/download").with(user(principalA)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"));

        // Student B cannot download Student A's resume
        mockMvc.perform(get("/resumes/" + resumeId + "/download").with(user(principalB)))
                .andExpect(status().isNotFound());
    }

    @Test
    void interviewPrepDashboardAndProfileWorkWithRealData() throws Exception {
        CustomUserDetails principalA = new CustomUserDetails(studentA);

        mockMvc.perform(get("/interview").with(user(principalA)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HashMap")));

        Long questionId = interviewQuestionRepository.findAll().get(0).getId();
        mockMvc.perform(post("/interview/" + questionId + "/complete")
                        .with(user(principalA))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/profile")
                        .with(user(principalA))
                        .with(csrf())
                        .param("fullName", "Alice Updated")
                        .param("email", "alice@test.edu")
                        .param("college", "RVCE")
                        .param("degreeBranch", "B.E. CSE")
                        .param("graduationYear", "2027")
                        .param("bio", "Java & Spring Boot enthusiast"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        mockMvc.perform(get("/dashboard").with(user(principalA)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Alice Updated")))
                .andExpect(content().string(containsString("Placement Readiness Index")));
    }
}
