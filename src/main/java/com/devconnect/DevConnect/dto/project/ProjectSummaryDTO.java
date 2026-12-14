package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

public class ProjectSummaryDTO {

    private Long projectId;
    private String title;
    private ProjectStatus status;

    public ProjectSummaryDTO() {
    }

    public ProjectSummaryDTO(Long projectId, String title, ProjectStatus status) {
        this.projectId = projectId;
        this.title = title;
        this.status = status;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }
}
