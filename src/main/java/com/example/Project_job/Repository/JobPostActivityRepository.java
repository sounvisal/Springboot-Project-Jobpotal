package com.example.Project_job.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Project_job.Entity.IRecruiterJobs;
import com.example.Project_job.Entity.JobPostActivity;

@Repository
public interface JobPostActivityRepository extends JpaRepository<JobPostActivity, Integer> {

    @Query(value = " SELECT COUNT(s.user_id) as totalCandidates, j.job_post_id, j.job_title, "
            + " l.id as locationId, l.city, l.state, l.country, "
            + " c.id as companyId, c.name "
            + " FROM job_post_activity j "
            + " INNER JOIN job_location l ON j.job_location_id = l.id "
            + " INNER JOIN job_company c ON j.job_company_id = c.id "
            + " LEFT JOIN job_seeker_apply s ON s.job = j.job_post_id "
            + " WHERE j.posted_by_id = :recruiter "
            + " GROUP BY j.job_post_id", nativeQuery = true)
    List<IRecruiterJobs> getRecruiterJobs(@Param("recruiter") int recruiter);

    @Query("SELECT j FROM JobPostActivity j WHERE "
            + "(:job IS NULL OR :job = '' OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', :job, '%'))) "
            + "AND (:location IS NULL OR :location = '' "
            + "OR LOWER(j.jobLocationId.city) LIKE LOWER(CONCAT('%', :location, '%')) "
            + "OR LOWER(j.jobLocationId.state) LIKE LOWER(CONCAT('%', :location, '%')) "
            + "OR LOWER(j.jobLocationId.country) LIKE LOWER(CONCAT('%', :location, '%')))")
    List<JobPostActivity> searchJobs(@Param("job") String job, @Param("location") String location);
}
