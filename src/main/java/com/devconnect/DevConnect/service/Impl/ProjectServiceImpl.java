package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    private Developer findOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Developer", "id", ownerId));
    }

    private List<Skill> findSkills(List<String> names) {
        if (names == null) {
            return List.of();
        }

        return names.stream()
                .map(name -> skillRepository.findByNameIgnoreCase(name)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Skill", "name", name)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project", "id", id));

        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }

        return projectRepository.findByDeveloperId(id).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Project project = new Project();

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(findOwner(request.getOwnerId()));
        project.setTechStack(findSkills(request.getTechStack()));

        Project saved = projectRepository.save(project);

        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(
            Long id, UpdateProjectRequestDTO request) {

        Project existing = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project", "id", id));

        existing.setProjectTitle(request.getProjectTitle());
        existing.setDescription(request.getDescription());
        existing.setGithubUrl(request.getGithubUrl());
        existing.setOwner(findOwner(request.getOwnerId()));
        existing.setTechStack(findSkills(request.getTechStack()));

        Project saved = projectRepository.save(existing);

        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(
            Long id, PatchProjectRequestDTO updatedValues) {

        Project existing = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project", "id", id));

        if (updatedValues.getProjectTitle() != null) {
            existing.setProjectTitle(updatedValues.getProjectTitle());
        }

        if (updatedValues.getDescription() != null) {
            existing.setDescription(updatedValues.getDescription());
        }

        if (updatedValues.getGithubUrl() != null) {
            existing.setGithubUrl(updatedValues.getGithubUrl());
        }

        if (updatedValues.getOwnerId() != null) {
            existing.setOwner(findOwner(updatedValues.getOwnerId()));
        }

        if (updatedValues.getTechStack() != null) {
            existing.setTechStack(findSkills(updatedValues.getTechStack()));
        }

        Project saved = projectRepository.save(existing);

        return ProjectResponseDTO.from(saved);
    }
}
