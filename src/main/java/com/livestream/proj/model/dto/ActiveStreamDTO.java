package com.livestream.proj.model.dto;

import com.livestream.proj.model.Stream;

public class ActiveStreamDTO {


    private Long id;

    private String streamId;

    private Long userId;

    private String title;

    private String description;

    private String category;

    private String thumbnail;

    private Boolean active;

    public ActiveStreamDTO() {
    }

    public ActiveStreamDTO(Long id, String streamId, Long userId, String title, String description, String category, String thumbnail, Boolean active) {
        this.id = id;
        this.streamId = streamId;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.thumbnail = thumbnail;
        this.active = active;
    }

    public ActiveStreamDTO(Stream stream)
    {
        this.id = stream.getId();
        this.streamId = stream.getStreamId();
        this.userId = stream.getUser().getId();
        this.title = stream.getTitle();
        this.description = stream.getDescription();
        this.category = stream.getCategory();
        this.thumbnail = stream.getThumbnail();
        this.active = stream.getActive();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStreamId() {
        return streamId;
    }

    public void setStreamId(String streamId) {
        this.streamId = streamId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "ActiveStreamDTO{" +
                "id=" + id +
                ", streamId='" + streamId + '\'' +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", category='" + category + '\'' +
                ", thumbnail='" + thumbnail + '\'' +
                ", active=" + active +
                '}';
    }
}
