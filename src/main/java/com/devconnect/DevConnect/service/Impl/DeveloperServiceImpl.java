package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", id));
    }

    private List<Skill> findSkills(List<String> skillNames) {
        if (skillNames == null) {
            return List.of();
        }

        return skillNames.stream()
                .map(name -> skillRepository.findByNameIgnoreCase(name)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Skill", "name", name)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloper(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(
                request.getEmail(), request.getPhoneNumber())) {
            return null;
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.addSkills(findSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(
            Long id, UpdateDeveloperRequestDTO request) {

        Developer developer = findDeveloper(id);

        boolean duplicateEmail =
                developerRepository.existsByEmailAndDeveloperIdNot(
                        request.getEmail(), id);

        boolean duplicatePhone =
                developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                        request.getPhoneNumber(), id);

        if (duplicateEmail || duplicatePhone) {
            return null;
        }

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        if (developer.getSkills() != null) {
            developer.getSkills().clear();
        }
        developer.addSkills(findSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
            Long id, PatchDeveloperRequestDTO updatedValues) {

        Developer developer = findDeveloper(id);

        if (updatedValues.getName() != null) {
            developer.setName(updatedValues.getName());
        }

        if (updatedValues.getEmail() != null) {
            String email = updatedValues.getEmail();
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, id)) {
                return null;
            }
            developer.setEmail(email);
        }

        if (updatedValues.getPhoneNumber() != null) {
            String phone = updatedValues.getPhoneNumber();
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, id)) {
                return null;
            }
            developer.setPhoneNumber(phone);
        }

        if (updatedValues.getBio() != null) {
            developer.setBio(updatedValues.getBio());
        }

        if (updatedValues.getGithubUrl() != null) {
            developer.setGitHubURL(updatedValues.getGithubUrl());
        }

        if (updatedValues.getLinkedInUrl() != null) {
            developer.setLinkedInURL(updatedValues.getLinkedInUrl());
        }

        if (updatedValues.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(updatedValues.getYearsOfExperience());
        }

        if (updatedValues.getSkills() != null) {
            if (developer.getSkills() != null) {
                developer.getSkills().clear();
            }
            developer.addSkills(findSkills(updatedValues.getSkills()));
        }

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }
}
