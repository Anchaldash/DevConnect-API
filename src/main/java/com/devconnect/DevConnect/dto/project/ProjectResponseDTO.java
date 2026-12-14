
package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private String ownerName;
    private List<String> techStack;
    private LocalDateTime createdAt;

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();

        dto.id = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.description = project.getDescription();
        dto.githubUrl = project.getGithubUrl();

        if (project.getOwner() != null) {
            dto.ownerId = project.getOwner().getDeveloperId();
            dto.ownerName = project.getOwner().getName();
        }

        dto.techStack = project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream()
                    .map(skill -> skill.getName())
                    .sorted()
                    .toList();

        dto.createdAt = project.getCreatedAt();

        return dto;
    }

    public Long getId() { return id; }
    public String getProjectTitle() { return projectTitle; }
    public String getDescription() { return description; }
    public String getGithubUrl() { return githubUrl; }
    public Long getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }
    public List<String> getTechStack() { return techStack; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
