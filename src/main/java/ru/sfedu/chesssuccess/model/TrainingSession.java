package ru.sfedu.chesssuccess.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Сущность тренировочного занятия (очного или онлайн).
 */
public class TrainingSession {

    private long id;
    private long childId;
    private long coachId;
    private LocalDateTime sessionDate;
    private boolean isOnline;
    private String topic;
    private int durationMinutes;
    private String homework;
    private String meetingLink;
    private boolean isAttended;
    private int cognitiveLoad;

    public TrainingSession() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getChildId() {
        return childId;
    }

    public void setChildId(long childId) {
        this.childId = childId;
    }

    public long getCoachId() {
        return coachId;
    }

    public void setCoachId(long coachId) {
        this.coachId = coachId;
    }

    public LocalDateTime getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDateTime sessionDate) {
        this.sessionDate = sessionDate;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public void setOnline(boolean online) {
        isOnline = online;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getHomework() {
        return homework;
    }

    public void setHomework(String homework) {
        this.homework = homework;
    }

    public String getMeetingLink() {
        return meetingLink;
    }

    public void setMeetingLink(String meetingLink) {
        this.meetingLink = meetingLink;
    }

    public boolean isAttended() {
        return isAttended;
    }

    public void setAttended(boolean attended) {
        isAttended = attended;
    }

    public int getCognitiveLoad() {
        return cognitiveLoad;
    }

    public void setCognitiveLoad(int cognitiveLoad) {
        this.cognitiveLoad = cognitiveLoad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TrainingSession)) return false;
        TrainingSession that = (TrainingSession) o;
        return id == that.id &&
                childId == that.childId &&
                coachId == that.coachId &&
                isOnline == that.isOnline &&
                durationMinutes == that.durationMinutes &&
                isAttended == that.isAttended &&
                cognitiveLoad == that.cognitiveLoad &&
                Objects.equals(topic, that.topic);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, childId, coachId, isOnline, topic, durationMinutes, isAttended, cognitiveLoad);
    }

    @Override
    public String toString() {
        return "TrainingSession{" +
                "id=" + id +
                ", childId=" + childId +
                ", coachId=" + coachId +
                ", topic='" + topic + '\'' +
                ", isOnline=" + isOnline +
                ", isAttended=" + isAttended +
                '}';
    }
}