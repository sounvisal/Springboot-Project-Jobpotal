package com.example.Project_job.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Project_job.Entity.UsersType;
import com.example.Project_job.Repository.UsersTypeRepository;

@Service
public class UsersTypeService {

    private final UsersTypeRepository usersTypeRepository;

    public UsersTypeService(UsersTypeRepository usersTypeRepository) {
        this.usersTypeRepository = usersTypeRepository;
    }

    /**
     * Get all user types for the registration dropdown
     */
    public List<UsersType> getAllUserTypes() {
        return usersTypeRepository.findAll();
    }
}
