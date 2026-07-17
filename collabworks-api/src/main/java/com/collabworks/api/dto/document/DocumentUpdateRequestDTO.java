package com.collabworks.api.dto.document;

public class DocumentUpdateRequestDTO {
    private String title;
    private String content;
    private Long version;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}