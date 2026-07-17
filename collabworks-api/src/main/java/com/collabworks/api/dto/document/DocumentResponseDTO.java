package com.collabworks.api.dto.document;

import java.time.LocalDateTime;

public class DocumentResponseDTO {
    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long version;
    private Long projectId;
    private String projectName;
    private Long createdById;
    private String createdByName;
    private String createdByEmail;

    public DocumentResponseDTO() {}

    public DocumentResponseDTO(Long id, String title, String content,
                               LocalDateTime createdAt, LocalDateTime updatedAt, Long version,
                               Long projectId, String projectName,
                               Long createdById, String createdByName, String createdByEmail) {
        this.id = id; this.title = title; this.content = content;
        this.createdAt = createdAt; this.updatedAt = updatedAt; this.version = version;
        this.projectId = projectId; this.projectName = projectName;
        this.createdById = createdById; this.createdByName = createdByName; this.createdByEmail = createdByEmail;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }
    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }
    public String getCreatedByEmail() { return createdByEmail; }
    public void setCreatedByEmail(String createdByEmail) { this.createdByEmail = createdByEmail; }
}