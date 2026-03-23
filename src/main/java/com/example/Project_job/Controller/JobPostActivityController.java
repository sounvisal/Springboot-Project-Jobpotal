package com.example.Project_job.Controller;

import java.util.Date;
import java.util.List;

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
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Project_job.Entity.JobPostActivity;
import com.example.Project_job.Entity.JobSeekerApply;
import com.example.Project_job.Entity.JobSeekerProfile;
import com.example.Project_job.Entity.JobSeekerSave;
import com.example.Project_job.Entity.RecruiterJobDto;
import com.example.Project_job.Entity.RecruiterProfile;
import com.example.Project_job.Entity.Users;
import com.example.Project_job.service.JobPostActivityService;
import com.example.Project_job.service.JobSeekerApplyService;
import com.example.Project_job.service.JobSeekerSaveService;
import com.example.Project_job.service.UsersService;

@Controller
public class JobPostActivityController {

    private final UsersService usersService;
    private final JobPostActivityService jobPostActivityService;
    private final JobSeekerApplyService jobSeekerApplyService;
    private final JobSeekerSaveService jobSeekerSaveService;

    @Autowired
    public JobPostActivityController(UsersService usersService, JobPostActivityService jobPostActivityService,
                                     JobSeekerApplyService jobSeekerApplyService, JobSeekerSaveService jobSeekerSaveService) {
        this.usersService = usersService;
        this.jobPostActivityService = jobPostActivityService;
        this.jobSeekerApplyService = jobSeekerApplyService;
        this.jobSeekerSaveService = jobSeekerSaveService;
    }

    @GetMapping("/dashboard/")
    public String getDashboard(Model model) {
        Object currentUserProfile = usersService.getcurrentUserProfile();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            String currentUserName = authentication.getName();
            model.addAttribute("username", currentUserName);
            if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("Recruiter"))) {
                List<RecruiterJobDto> recruiterJobs = jobPostActivityService
                        .getRecruiterJobs(((RecruiterProfile) currentUserProfile).getUserAccountId());
                model.addAttribute("jobPost", recruiterJobs);
            } else {
                // Job Seeker: load all jobs with isActive/isSaved flags
                List<JobPostActivity> jobPost = jobPostActivityService.getAll();
                JobSeekerProfile jobSeekerProfile = (JobSeekerProfile) currentUserProfile;
                List<JobSeekerApply> jobSeekerApplyList = jobSeekerApplyService.getCandidatesJobs(jobSeekerProfile);
                List<JobSeekerSave> jobSeekerSaveList = jobSeekerSaveService.getCandidatesSavedJobs(jobSeekerProfile);

                for (JobPostActivity job : jobPost) {
                    boolean isApplied = jobSeekerApplyList.stream()
                            .anyMatch(a -> a.getJob().getJobPostId() == job.getJobPostId());
                    boolean isSaved = jobSeekerSaveList.stream()
                            .anyMatch(s -> s.getJob().getJobPostId() == job.getJobPostId());
                    job.setIsActive(isApplied);
                    job.setIsSaved(isSaved);
                }
                model.addAttribute("jobPost", jobPost);
            }
        }
        model.addAttribute("user", currentUserProfile);
        return "dashboard";
    }

    @GetMapping("/dashboard/add")
    public String addJobs(Model model) {
        model.addAttribute("jobPostActivity", new JobPostActivity());
        model.addAttribute("user", usersService.getcurrentUserProfile());
        return "add-jobs";
    }

    @PostMapping("/dashboard/addNew")
    public String addNew(JobPostActivity jobPostActivity, Model model) {
        Users user = usersService.getCurrentUser();
        if (user != null) {
            jobPostActivity.setPostedById(user);
        }
        jobPostActivity.setPostedDate(new Date());
        model.addAttribute("jobPostActivity", jobPostActivity);
        jobPostActivityService.addNew(jobPostActivity);
        return "redirect:/dashboard/";
    }

    @PostMapping("/dashboard/edit/{id}")
    public String editJob(@PathVariable int id, Model model) {
        JobPostActivity jobPostActivity = jobPostActivityService.getOne(id);
        model.addAttribute("jobPostActivity", jobPostActivity);
        model.addAttribute("user", usersService.getcurrentUserProfile());
        return "add-jobs";
    }

    @PostMapping("/dashboard/deleteJob/{id}")
    public String deleteJob(@PathVariable int id) {
        jobPostActivityService.delete(id);
        return "redirect:/dashboard/";
    }

    @GetMapping("/global-search/")
    public String globalSearch(@RequestParam(value = "job", required = false) String job,
                               @RequestParam(value = "location", required = false) String location,
                               Model model) {
        List<JobPostActivity> searchResults = jobPostActivityService.searchJobs(job, location);
        model.addAttribute("jobPost", searchResults);
        model.addAttribute("job", job);
        model.addAttribute("location", location);
        return "global-search";
    }
}
