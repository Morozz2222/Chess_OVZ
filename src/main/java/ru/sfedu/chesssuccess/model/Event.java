package ru.sfedu.chesssuccess.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Сущность мастер-класса или образовательного мероприятия (наследуется от BaseEvent).
 */
public class Event extends BaseEvent {

    private String speaker;
    private int maxParticipants;
    private String topic;
    private String targetAudience;
    private LocalDate registrationDeadline;
    private double budget;

    public Event() {
    }

    public Event(long id, String title, String location, LocalDateTime eventDate,
                 String description, boolean isOnline, int durationDays, String organizerName,
                 String speaker, int maxParticipants, String topic,
                 String targetAudience, LocalDate registrationDeadline, double budget) {
        super(id, title, location, eventDate, description, isOnline, durationDays, organizerName);
        this.speaker = speaker;
        this.maxParticipants = maxParticipants;
        this.topic = topic;
        this.targetAudience = targetAudience;
        this.registrationDeadline = registrationDeadline;
        this.budget = budget;
    }

    public String getSpeaker() {
        return speaker;
    }

    public void setSpeaker(String speaker) {
        this.speaker = speaker;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }

    public LocalDate getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDate registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Event)) return false;
        if (!super.equals(o)) return false;
        Event event = (Event) o;
        return maxParticipants == event.maxParticipants &&
                Double.compare(event.budget, budget) == 0 &&
                Objects.equals(speaker, event.speaker) &&
                Objects.equals(topic, event.topic);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), speaker, maxParticipants, topic, budget);
    }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + getId() +
                ", title='" + getTitle() + '\'' +
                ", speaker='" + speaker + '\'' +
                ", topic='" + topic + '\'' +
                '}';
    }
}