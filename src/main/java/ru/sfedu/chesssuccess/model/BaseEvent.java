package ru.sfedu.chesssuccess.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Базовый абстрактный класс мероприятия (турнир, мастер-класс, встреча).
 */
public abstract class BaseEvent {

    private long id;
    private String title;
    private String location;
    private LocalDateTime eventDate;
    private String description;
    private boolean isOnline;
    private int durationDays;
    private String organizerName;

    public BaseEvent() {
    }

    public BaseEvent(long id, String title, String location, LocalDateTime eventDate,
                     String description, boolean isOnline, int durationDays, String organizerName) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.eventDate = eventDate;
        this.description = description;
        this.isOnline = isOnline;
        this.durationDays = durationDays;
        this.organizerName = organizerName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDateTime eventDate) {
        this.eventDate = eventDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public void setOnline(boolean online) {
        isOnline = online;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public void setOrganizerName(String organizerName) {
        this.organizerName = organizerName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEvent)) return false;
        BaseEvent baseEvent = (BaseEvent) o;
        return id == baseEvent.id &&
                isOnline == baseEvent.isOnline &&
                durationDays == baseEvent.durationDays &&
                Objects.equals(title, baseEvent.title) &&
                Objects.equals(location, baseEvent.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, location, isOnline, durationDays);
    }

    @Override
    public String toString() {
        return "BaseEvent{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", location='" + location + '\'' +
                ", isOnline=" + isOnline +
                '}';
    }
}