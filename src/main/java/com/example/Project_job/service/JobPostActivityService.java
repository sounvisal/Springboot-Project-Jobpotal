package com.example.Project_job.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Project_job.Entity.IRecruiterJobs;
import com.example.Project_job.Entity.JobCompany;
import com.example.Project_job.Entity.JobLocation;
import com.example.Project_job.Entity.JobPostActivity;
import com.example.Project_job.Entity.RecruiterJobDto;
import com.example.Project_job.Repository.JobPostActivityRepository;

@Service
public class JobPostActivityService {

    private final JobPostActivityRepository jobPostActivityRepository;

    @Autowired
    public JobPostActivityService(JobPostActivityRepository jobPostActivityRepository) {
        this.jobPostActivityRepository = jobPostActivityRepository;
    }

    public JobPostActivity addNew(JobPostActivity jobPostActivity) {
        return jobPostActivityRepository.save(jobPostActivity);
    }

    public List<JobPostActivity> getAll() {
        return jobPostActivityRepository.findAll();
    }

    public List<RecruiterJobDto> getRecruiterJobs(int recruiter) {
        List<IRecruiterJobs> recruiterJobDtos = jobPostActivityRepository.getRecruiterJobs(recruiter);
        List<RecruiterJobDto> recruiterJobDtosList = new ArrayList<>();
        for (IRecruiterJobs rec : recruiterJobDtos) {
            JobLocation loc = new JobLocation(rec.getLocationId(), rec.getCity(), rec.getState(), rec.getCountry());
            JobCompany comp = new JobCompany(rec.getCompanyId(), rec.getName(), "");
            recruiterJobDtosList.add(new RecruiterJobDto(rec.getTotalCandidates(), rec.getJob_post_id(),
                    rec.getJob_title(), loc, comp));
        }
        return recruiterJobDtosList;
    }

    public JobPostActivity getOne(int id) {
        return jobPostActivityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job Not Found"));
    }

    public void delete(int id) {
        jobPostActivityRepository.deleteById(id);
    }

    public List<JobPostActivity> searchJobs(String job, String location) {
        return jobPostActivityRepository.searchJobs(job, location);
    }
}
