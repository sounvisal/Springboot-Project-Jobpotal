package com.example.Project_job.Controller;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.example.Project_job.Entity.JobPostActivity;
import com.example.Project_job.Entity.JobSeekerApply;
import com.example.Project_job.Entity.JobSeekerProfile;
import com.example.Project_job.Entity.JobSeekerSave;
import com.example.Project_job.service.JobPostActivityService;
import com.example.Project_job.service.JobSeekerApplyService;
import com.example.Project_job.service.JobSeekerSaveService;
import com.example.Project_job.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class JobSeekerApplyController {

    private final JobPostActivityService jobPostActivityService;
    private final UsersService usersService;
    private final JobSeekerApplyService jobSeekerApplyService;
    private final JobSeekerSaveService jobSeekerSaveService;

    @Autowired
    public JobSeekerApplyController(JobPostActivityService jobPostActivityService, UsersService usersService,
                                    JobSeekerApplyService jobSeekerApplyService, JobSeekerSaveService jobSeekerSaveService) {
        this.jobPostActivityService = jobPostActivityService;
        this.usersService = usersService;
        this.jobSeekerApplyService = jobSeekerApplyService;
        this.jobSeekerSaveService = jobSeekerSaveService;
    }

    @GetMapping("job-details-apply/{id}")
    public String display(@PathVariable("id") int id, Model model) {
        JobPostActivity jobDetails = jobPostActivityService.getOne(id);
        List<JobSeekerApply> jobSeekerApplyList = jobSeekerApplyService.getJobCandidates(jobDetails);

        model.addAttribute("jobDetails", jobDetails);
        model.addAttribute("user", usersService.getcurrentUserProfile());
        model.addAttribute("applyList", jobSeekerApplyList);

        // Provide an empty object for the form binding
        model.addAttribute("applyJob", new JobSeekerApply());

        // Check if current user already applied / saved
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean alreadyApplied = false;
        boolean alreadySaved = false;

        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("Job Seeker"))) {
                Object profile = usersService.getcurrentUserProfile();
                if (profile instanceof JobSeekerProfile) {
                    JobSeekerProfile seekerProfile = (JobSeekerProfile) profile;
                    alreadyApplied = jobSeekerApplyList.stream()
                            .anyMatch(a -> a.getUserId().getUserAccountId() == seekerProfile.getUserAccountId());

                    List<JobSeekerSave> savedList = jobSeekerSaveService.getJobSaves(jobDetails);
                    alreadySaved = savedList.stream()
                            .anyMatch(s -> s.getUserId().getUserAccountId() == seekerProfile.getUserAccountId());
                }
            }
        }
        model.addAttribute("alreadyApplied", alreadyApplied);
        model.addAttribute("alreadySaved", alreadySaved);

        return "job-details";
    }

    @PostMapping("job-details/apply/{id}")
    public String apply(@PathVariable("id") int id, JobSeekerApply jobSeekerApply) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            Object profile = usersService.getcurrentUserProfile();
            if (profile instanceof JobSeekerProfile) {
                JobPostActivity jobPostActivity = jobPostActivityService.getOne(id);
                JobSeekerApply newApply = new JobSeekerApply();
                newApply.setUserId((JobSeekerProfile) profile);
                newApply.setJob(jobPostActivity);
                newApply.setApplyDate(new Date());
                jobSeekerApplyService.addNew(newApply);
            }
        }
        return "redirect:/job-details-apply/" + id;
    }

    @PostMapping("job-details/save/{id}")
    public String save(@PathVariable("id") int id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            Object profile = usersService.getcurrentUserProfile();
            if (profile instanceof JobSeekerProfile) {
                JobPostActivity jobPostActivity = jobPostActivityService.getOne(id);
                JobSeekerSave newSave = new JobSeekerSave();
                newSave.setUserId((JobSeekerProfile) profile);
                newSave.setJob(jobPostActivity);
                newSave.setSaveDate(new Date());
                jobSeekerSaveService.addNew(newSave);
            }
        }
        return "redirect:/job-details-apply/" + id;
    }

    @GetMapping("/saved-jobs/")
    public String savedJobs(Model model) {
        Object currentUserProfile = usersService.getcurrentUserProfile();
        model.addAttribute("user", currentUserProfile);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            String currentUserName = authentication.getName();
            model.addAttribute("username", currentUserName);
        }

        if (currentUserProfile instanceof JobSeekerProfile) {
            List<JobSeekerSave> savedJobs = jobSeekerSaveService.getCandidatesSavedJobs((JobSeekerProfile) currentUserProfile);

            // Set isSaved flag on each job for display
            List<JobSeekerApply> appliedJobs = jobSeekerApplyService.getCandidatesJobs((JobSeekerProfile) currentUserProfile);
            List<JobPostActivity> jobPosts = savedJobs.stream().map(JobSeekerSave::getJob).toList();
            for (JobPostActivity job : jobPosts) {
                job.setIsSaved(true);
                boolean isApplied = appliedJobs.stream()
                        .anyMatch(a -> a.getJob().getJobPostId() == job.getJobPostId());
                job.setIsActive(isApplied);
            }
            model.addAttribute("jobPost", jobPosts);
        }
        return "dashboard";
    }
}
