package com.example.Project_job.Controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.example.Project_job.Entity.JobSeekerProfile;
import com.example.Project_job.Entity.Skills;
import com.example.Project_job.Entity.Users;
import com.example.Project_job.Repository.UsersRepository;
import com.example.Project_job.service.JobSeekerProfileService;
import com.example.Project_job.util.FileUploadUtil;

@Controller
@RequestMapping("/job-seeker-profile")
public class JobSeekerProfileController {

    private final JobSeekerProfileService jobSeekerProfileService;
    private final UsersRepository usersRepository;

    @Autowired
    public JobSeekerProfileController(JobSeekerProfileService jobSeekerProfileService, UsersRepository usersRepository) {
        this.jobSeekerProfileService = jobSeekerProfileService;
        this.usersRepository = usersRepository;
    }

    @GetMapping("/")
    public String getJobSeekerProfile(Model model) {
        JobSeekerProfile jobSeekerProfile = new JobSeekerProfile();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<Skills> skills = new ArrayList<>();

        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            Users user = usersRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            Optional<JobSeekerProfile> seekerProfile = jobSeekerProfileService.getOne(user.getUserId());
            if (seekerProfile.isPresent()) {
                jobSeekerProfile = seekerProfile.get();
                if (jobSeekerProfile.getSkills() == null || jobSeekerProfile.getSkills().isEmpty()) {
                    skills.add(new Skills());
                    jobSeekerProfile.setSkills(skills);
                }
            } else {
                skills.add(new Skills());
                jobSeekerProfile.setSkills(skills);
            }
        }
        model.addAttribute("profile", jobSeekerProfile);
        model.addAttribute("skills", jobSeekerProfile.getSkills());
        return "job-seeker-profile";
    }

    @GetMapping("/{id}")
    public String showJobSeekerProfile(@PathVariable int id, Model model) {
        Optional<JobSeekerProfile> seekerProfile = jobSeekerProfileService.getOne(id);
        JobSeekerProfile profile = seekerProfile.orElse(new JobSeekerProfile());
        if (profile.getSkills() == null || profile.getSkills().isEmpty()) {
            List<Skills> skills = new ArrayList<>();
            skills.add(new Skills());
            profile.setSkills(skills);
        }
        model.addAttribute("profile", profile);
        model.addAttribute("skills", profile.getSkills());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            model.addAttribute("currentProfile", true);
        }
        return "job-seeker-profile";
    }

    @GetMapping("/downloadResume/{id}")
    @ResponseBody
    public ResponseEntity<Resource> downloadResume(@PathVariable int id) {
        Optional<JobSeekerProfile> seekerProfile = jobSeekerProfileService.getOne(id);
        if (seekerProfile.isEmpty() || seekerProfile.get().getResume() == null || seekerProfile.get().getResume().isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        JobSeekerProfile profile = seekerProfile.get();
        String resumeFileName = profile.getResume();
        Path filePath = Paths.get("photos/job-seeker-photos/" + profile.getUserAccountId() + "/" + resumeFileName).toAbsolutePath();
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resumeFileName + "\"")
                        .body(resource);
            }
        } catch (Exception e) {
            System.out.println("Resume download error: " + e.getMessage());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/addNew")
    public String addNew(JobSeekerProfile jobSeekerProfile,
                         @RequestParam("image") MultipartFile image,
                         @RequestParam("pdf") MultipartFile pdf,
                         Model model) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof AnonymousAuthenticationToken)) {
            Users user = usersRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            jobSeekerProfile.setUserId(user);
            jobSeekerProfile.setUserAccountId(user.getUserId());
        }

        // Handle skills - link back to profile
        List<Skills> skillsList = jobSeekerProfile.getSkills();
        if (skillsList != null) {
            for (Skills skill : skillsList) {
                skill.setJobSeekerProfile(jobSeekerProfile);
            }
        }

        model.addAttribute("profile", jobSeekerProfile);
        model.addAttribute("skills", skillsList);

        String imageFileName = "";
        String uploadDir = "photos/job-seeker-photos/" + jobSeekerProfile.getUserAccountId();
        Files.createDirectories(Paths.get(uploadDir));

        // Handle profile photo
        if (image != null && !image.getOriginalFilename().isEmpty()) {
            imageFileName = StringUtils.cleanPath(Objects.requireNonNull(image.getOriginalFilename()));
            jobSeekerProfile.setProfilePhoto(imageFileName);
        }

        // Handle resume PDF
        if (pdf != null && !pdf.getOriginalFilename().isEmpty()) {
            String resumeFileName = StringUtils.cleanPath(Objects.requireNonNull(pdf.getOriginalFilename()));
            jobSeekerProfile.setResume(resumeFileName);
            try {
                FileUploadUtil.savFile(uploadDir, resumeFileName, pdf);
            } catch (IOException e) {
                System.out.println("Resume upload error: " + e.getMessage());
            }
        }

        JobSeekerProfile savedProfile = jobSeekerProfileService.addNew(jobSeekerProfile);

        if (!imageFileName.isEmpty()) {
            try {
                FileUploadUtil.savFile(uploadDir, imageFileName, image);
            } catch (IOException e) {
                System.out.println("Image upload error: " + e.getMessage());
            }
        }

        return "redirect:/dashboard/";
    }
}
