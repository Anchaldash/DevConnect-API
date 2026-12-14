
package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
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
import java.util.Map;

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
        return developerRepository.findAll()
                .stream()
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
        return developerRepository.getDeveloperBySkill(skill)
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO request) {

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

        return DeveloperResponseDTO.from(
                developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(
            Long id, CreateDeveloperRequestDTO request) {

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

        return DeveloperResponseDTO.from(
                developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
            Long id, Map<String, Object> updatedValues) {

        Developer developer = findDeveloper(id);

        if (updatedValues.containsKey("name")
                && updatedValues.get("name") != null) {
            developer.setName((String) updatedValues.get("name"));
        }

        if (updatedValues.containsKey("email")
                && updatedValues.get("email") != null) {
            String email = (String) updatedValues.get("email");
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, id)) {
                return null;
            }
            developer.setEmail(email);
        }

        if (updatedValues.containsKey("phoneNumber")
                && updatedValues.get("phoneNumber") != null) {
            String phone = (String) updatedValues.get("phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, id)) {
                return null;
            }
            developer.setPhoneNumber(phone);
        }

        if (updatedValues.containsKey("bio")
                && updatedValues.get("bio") != null) {
            developer.setBio((String) updatedValues.get("bio"));
        }

        if (updatedValues.containsKey("githubUrl")
                && updatedValues.get("githubUrl") != null) {
            developer.setGitHubURL((String) updatedValues.get("githubUrl"));
        }

        if (updatedValues.containsKey("linkedInUrl")
                && updatedValues.get("linkedInUrl") != null) {
            developer.setLinkedInURL((String) updatedValues.get("linkedInUrl"));
        }

        if (updatedValues.containsKey("yearsOfExperience")
                && updatedValues.get("yearsOfExperience") != null) {
            developer.setYearsOfExperience(
                    ((Number) updatedValues.get("yearsOfExperience")).doubleValue());
        }

        if (updatedValues.containsKey("skills")
                && updatedValues.get("skills") != null) {
            if (developer.getSkills() != null) {
                developer.getSkills().clear();
            }

            List<String> skillNames =
                    (List<String>) updatedValues.get("skills");
            developer.addSkills(findSkills(skillNames));
        }

        return DeveloperResponseDTO.from(
                developerRepository.save(developer));
    }
}
