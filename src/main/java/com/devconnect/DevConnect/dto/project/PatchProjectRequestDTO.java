package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Request DTO for partial project update (PATCH /api/v1/projects/{id}).
 * Omitted fields remain unchanged.
 * Explicit null on members clears the project's member list.
 * Explicit null or blank on required non-null fields (title, description, status, ownerId)
 * is rejected with 400 Bad Request.
 */
public class PatchProjectRequestDTO {

    private String title;
    private boolean titleProvided;

    private String description;
    private boolean descriptionProvided;

    private ProjectStatus status;
    private boolean statusProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    private List<ProjectMemberRequestDTO> members;
    private boolean membersProvided;

    public PatchProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    @JsonIgnore
    public boolean isTitleProvided() {
        return titleProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    @JsonIgnore
    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusProvided = true;
    }

    @JsonIgnore
    public boolean isStatusProvided() {
        return statusProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    @JsonIgnore
    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersProvided = true;
    }

    @JsonIgnore
    public boolean isMembersProvided() {
        return membersProvided;
    }
}
