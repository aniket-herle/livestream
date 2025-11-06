package com.livestream.proj.model;

import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name="streams")
public class Stream {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="streamId",nullable = false)
    private String streamId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")

    private User user;
    @Column(name="title",nullable = false)
    private String title;

    @Column(name="description",nullable = false)

    private String description;
    @Column(name="category",nullable = false)
    private String category;

    @Column(name="thumbnail",nullable = false)
    private String thumbnail;

    @Column(name="active")
    private Boolean active;

    @Column(name="startTime")
    @Temporal(TemporalType.TIMESTAMP)
    private Date startTime;

    @Column(name="endTime")
    @Temporal(TemporalType.TIMESTAMP)
    private Date endTime;


    @Column(name="channelId")
    private String channelId;

    @Column(columnDefinition = "boolean default false")
    private Boolean isScheduled;

    public Stream() {
    }

    public Stream(Long id, String streamId, User user, String title, String description, String category, String thumbnail, Boolean active, Date startTime, Date endTime, String channelId, Boolean isScheduled) {
        this.id = id;
        this.streamId = streamId;
        this.user = user;
        this.title = title;
        this.description = description;
        this.category = category;
        this.thumbnail = thumbnail;
        this.active = active;
        this.startTime = startTime;
        this.endTime = endTime;
        this.channelId = channelId;
        this.isScheduled = isScheduled;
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


    @Override
    public String toString() {
        return "Stream{" +
                "id=" + id +
                ", streamId='" + streamId + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", category='" + category + '\'' +
                ", thumbnail='" + thumbnail + '\'' +
                '}';
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }


    public long getDaysAgo() {
        // Get the current date and time
        Date currentDate = new Date();

        // Get the start time of the stream
        Date streamStartTime = getStartTime();
        if(streamStartTime==null)
        {
            streamStartTime=new Date();
        }
        // Calculate the time difference in milliseconds
        long timeDifference = currentDate.getTime() - streamStartTime.getTime();

        // Calculate the number of days
        long daysAgo = timeDifference / (24 * 60 * 60 * 1000);

        return daysAgo;
    }

    public Boolean getScheduled() {
        return isScheduled;
    }

    public void setScheduled(Boolean scheduled) {
        isScheduled = scheduled;
    }
}

