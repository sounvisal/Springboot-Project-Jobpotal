package com.example.Project_job.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Project_job.Entity.UsersType;

@Repository
public interface UsersTypeRepository extends JpaRepository<UsersType, Integer> {
}
