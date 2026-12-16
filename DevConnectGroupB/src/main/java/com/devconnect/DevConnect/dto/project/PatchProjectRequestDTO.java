package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Setter tracking preserves omitted fields and allows explicit null handling. */
public class PatchProjectRequestDTO {
    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<Long> memberIds;

    @JsonIgnore
    private final Set<String> suppliedFields = new HashSet<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; suppliedFields.add("title"); }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; suppliedFields.add("description"); }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; suppliedFields.add("status"); }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; suppliedFields.add("ownerId"); }
    public List<Long> getMemberIds() { return memberIds; }
    public void setMemberIds(List<Long> memberIds) { this.memberIds = memberIds; suppliedFields.add("memberIds"); }

    @JsonIgnore
    public boolean has(String field) { return suppliedFields.contains(field); }
}
