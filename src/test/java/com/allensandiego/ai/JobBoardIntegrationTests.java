package com.allensandiego.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.Job;
import com.allensandiego.ai.domain.JobStatus;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.repository.ApplicationRepository;
import com.allensandiego.ai.repository.CandidateProfileRepository;
import com.allensandiego.ai.repository.EmployerProfileRepository;
import com.allensandiego.ai.repository.JobRepository;
import com.allensandiego.ai.repository.UserRepository;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:jobboard-it;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class JobBoardIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployerProfileRepository employerProfileRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateProfileRepository candidateProfileRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Test
    void seedDataMeetsPrdMinimums() {
        assertTrue(employerProfileRepository.count() >= 10, "PRD requires at least 10 employer profiles");

        List<Job> jobs = jobRepository.findAll();
        long published = jobs.stream().filter(job -> job.getStatus() == JobStatus.PUBLISHED).count();
        long draft = jobs.stream().filter(job -> job.getStatus() == JobStatus.DRAFT).count();
        long closed = jobs.stream().filter(job -> job.getStatus() == JobStatus.CLOSED).count();

        assertTrue(published >= 30, "PRD requires at least 30 published jobs");
        assertTrue(draft >= 5, "PRD requires at least 5 draft jobs");
        assertTrue(closed >= 5, "PRD requires at least 5 closed jobs");
    }

    @Test
    void publicJobBrowseIsAccessibleWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/jobs"))
                .andExpect(status().isOk())
                .andExpect(view().name("jobs/list"))
                .andExpect(model().attributeHasNoErrors());
    }

    @Test
    void jobListOnlyContainsPublishedJobs() throws Exception {
        var result = mockMvc.perform(get("/jobs")).andReturn();

        @SuppressWarnings("unchecked")
        List<Job> jobs = (List<Job>) result.getModelAndView().getModel().get("jobs");

        assertFalse(jobs.isEmpty());
        assertTrue(jobs.stream().allMatch(job -> job.getStatus() == JobStatus.PUBLISHED));
    }

    @Test
    void draftAndClosedJobsAreNotVisible() throws Exception {
        Job draft = jobRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.DRAFT)
                .findFirst().orElseThrow();
        Job closed = jobRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.CLOSED)
                .findFirst().orElseThrow();

        mockMvc.perform(get("/jobs/" + draft.getId())).andExpect(status().isNotFound());
        mockMvc.perform(get("/jobs/" + closed.getId())).andExpect(status().isNotFound());
    }

    @Test
    void publishedJobDetailIsPublic() throws Exception {
        Job published = jobRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.PUBLISHED)
                .findFirst().orElseThrow();

        mockMvc.perform(get("/jobs/" + published.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobs/detail"));
    }

    @Test
    void employerProfileIsPublic() throws Exception {
        Long employerId = employerProfileRepository.findAll().get(0).getId();

        mockMvc.perform(get("/employers/" + employerId))
                .andExpect(status().isOk())
                .andExpect(view().name("employers/detail"));
    }

    @Test
    void candidateRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/applications"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/authentication/login"));
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void administratorCannotAccessCandidateRoutes() throws Exception {
        mockMvc.perform(get("/applications").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/profile/work-history").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void candidateDashboardRendersProfileSummary() throws Exception {
        mockMvc.perform(get("/dashboard").with(user("juan").roles("CANDIDATE")))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("profile", "experienceSummary"));
    }

    @Test
    void administratorDashboardIsNeutral() throws Exception {
        mockMvc.perform(get("/dashboard").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attribute("admin", true))
                .andExpect(model().attributeDoesNotExist("profile"));
    }

    @Test
    void candidateCannotViewAnotherCandidatesWorkHistory() throws Exception {
        Long juanProfileId = profileOf("juan").getId();
        Long foreignRecordId = workExperienceIdOf(juanProfileId);

        mockMvc.perform(get("/profile/work-history/" + foreignRecordId + "/edit")
                        .with(user("maria").roles("CANDIDATE")))
                .andExpect(status().isNotFound());
    }

    @Test
    void candidateCannotEditAnotherCandidatesAddress() throws Exception {
        Long juanProfileId = profileOf("juan").getId();
        Long foreignAddressId = addressIdOf(juanProfileId);

        mockMvc.perform(get("/profile/addresses/" + foreignAddressId + "/edit")
                        .with(user("maria").roles("CANDIDATE")))
                .andExpect(status().isNotFound());
    }

    @Test
    void candidateOwnRecordsAreAccessible() throws Exception {
        Long juanProfileId = profileOf("juan").getId();
        Long ownRecordId = workExperienceIdOf(juanProfileId);

        mockMvc.perform(get("/profile/work-history/" + ownRecordId + "/edit")
                        .with(user("juan").roles("CANDIDATE")))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/work-history-form"));
    }

    @Test
    void duplicateApplicationIsRejected() throws Exception {
        CandidateProfile juan = profileOf("juan");
        Long publishedJobId = jobRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.PUBLISHED)
                .map(Job::getId)
                .filter(id -> !applicationRepository.existsByCandidateProfileIdAndJobId(juan.getId(), id))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/jobs/" + publishedJobId + "/apply")
                        .with(user("juan").roles("CANDIDATE"))
                        .with(csrf())
                        .param("coverLetter", "First application"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectsToApplications());

        mockMvc.perform(post("/jobs/" + publishedJobId + "/apply")
                        .with(user("juan").roles("CANDIDATE"))
                        .with(csrf())
                        .param("coverLetter", "Duplicate application"))
                .andExpect(status().isOk())
                .andExpect(view().name("jobs/apply"));

        long count = applicationRepository.findByCandidateProfileIdOrderBySubmittedAtDesc(juan.getId()).stream()
                .filter(application -> application.getJob().getId().equals(publishedJobId))
                .count();
        assertEquals(1, count, "Duplicate application must not create a second record");

        applicationRepository.delete(applicationRepository
                .findByCandidateProfileIdOrderBySubmittedAtDesc(juan.getId()).stream()
                .filter(application -> application.getJob().getId().equals(publishedJobId))
                .findFirst().orElseThrow());
    }

    @Test
    void incompleteCompensationIsRejected() throws Exception {
        CandidateProfile maria = profileOf("maria");
        Long publishedJobId = jobRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.PUBLISHED)
                .map(Job::getId)
                .filter(id -> !applicationRepository.existsByCandidateProfileIdAndJobId(maria.getId(), id))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/jobs/" + publishedJobId + "/apply")
                        .with(user("maria").roles("CANDIDATE"))
                        .with(csrf())
                        .param("expectedSalaryAmount", "50000"))
                .andExpect(status().isOk())
                .andExpect(view().name("jobs/apply"));

        mockMvc.perform(post("/jobs/" + publishedJobId + "/apply")
                        .with(user("maria").roles("CANDIDATE"))
                        .with(csrf())
                        .param("expectedSalaryCurrency", "PHP"))
                .andExpect(status().isOk())
                .andExpect(view().name("jobs/apply"));

        assertFalse(applicationRepository.existsByCandidateProfileIdAndJobId(maria.getId(), publishedJobId),
                "Incomplete compensation must not create an application");
    }

    @Test
    void completeCompensationIsAccepted() throws Exception {
        CandidateProfile maria = profileOf("maria");
        Long publishedJobId = jobRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.PUBLISHED)
                .map(Job::getId)
                .filter(id -> !applicationRepository.existsByCandidateProfileIdAndJobId(maria.getId(), id))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/jobs/" + publishedJobId + "/apply")
                        .with(user("maria").roles("CANDIDATE"))
                        .with(csrf())
                        .param("coverLetter", "I would love to join the team.")
                        .param("expectedSalaryAmount", "60000")
                        .param("expectedSalaryCurrency", "PHP")
                        .param("expectedSalaryPeriod", "MONTH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectsToApplications());

        assertTrue(applicationRepository.existsByCandidateProfileIdAndJobId(maria.getId(), publishedJobId));

        applicationRepository.delete(applicationRepository
                .findByCandidateProfileIdOrderBySubmittedAtDesc(maria.getId()).stream()
                .filter(application -> application.getJob().getId().equals(publishedJobId))
                .findFirst().orElseThrow());
    }

    @Test
    void applicationsListShowsOnlyOwnApplications() throws Exception {
        var result = mockMvc.perform(get("/applications").with(user("juan").roles("CANDIDATE")))
                .andExpect(status().isOk())
                .andExpect(view().name("applications/list"))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<com.allensandiego.ai.domain.Application> applications =
                (List<com.allensandiego.ai.domain.Application>) result.getModelAndView().getModel().get("applications");

        Long juanProfileId = profileOf("juan").getId();
        assertTrue(applications.stream()
                .allMatch(application -> application.getCandidateProfile().getId().equals(juanProfileId)));
    }

    private CandidateProfile profileOf(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        return candidateProfileRepository.findByUserId(user.getId()).orElseThrow();
    }

    private Long workExperienceIdOf(Long profileId) {
        return profileId.equals(1L) ? 1L : 3L;
    }

    private Long addressIdOf(Long profileId) {
        return profileId.equals(1L) ? 1L : 3L;
    }

    private org.springframework.test.web.servlet.ResultMatcher redirectsToApplications() {
        return result -> {
            String location = result.getResponse().getRedirectedUrl();
            assertTrue(location != null && location.endsWith("/applications"),
                    "Expected redirect to /applications but was: " + location);
        };
    }

}