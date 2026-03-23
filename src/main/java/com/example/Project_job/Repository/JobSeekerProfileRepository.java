package com.example.Project_job.Repository;

import com.example.Project_job.Entity.JobSeekerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface JobSeekerProfileRepository extends JpaRepository<JobSeekerProfile, Integer> {
    
}
