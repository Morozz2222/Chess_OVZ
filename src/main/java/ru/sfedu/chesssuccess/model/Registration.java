package ru.sfedu.chesssuccess.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Заявка на участие в событии/турнире с данными «Карты доступности».
 */
public class Registration {

    private long id;
    private long childId;
    private long eventId;
    private String specialNeeds;
    private boolean needsAccompaniment;
    private String dietaryRestrictions;
    private String emergencyContact;
    private String assignedGroup;
    private String status;
    private LocalDateTime createdAt;

    public Registration() {
    }

    public Registration(long id, long childId, long eventId, String specialNeeds,
                        boolean needsAccompaniment, String dietaryRestrictions,
                        String status, LocalDateTime createdAt) {
        this.id = id;
        this.childId = childId;
        this.eventId = eventId;
        this.specialNeeds = specialNeeds;
        this.needsAccompaniment = needsAccompaniment;
        this.dietaryRestrictions = dietaryRestrictions;
        this.status = status;
        this.createdAt = createdAt;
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

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

    public String getSpecialNeeds() {
        return specialNeeds;
    }

    public void setSpecialNeeds(String specialNeeds) {
        this.specialNeeds = specialNeeds;
    }

    public boolean isNeedsAccompaniment() {
        return needsAccompaniment;
    }

    public void setNeedsAccompaniment(boolean needsAccompaniment) {
        this.needsAccompaniment = needsAccompaniment;
    }

    public String getDietaryRestrictions() {
        return dietaryRestrictions;
    }

    public void setDietaryRestrictions(String dietaryRestrictions) {
        this.dietaryRestrictions = dietaryRestrictions;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getAssignedGroup() {
        return assignedGroup;
    }

    public void setAssignedGroup(String assignedGroup) {
        this.assignedGroup = assignedGroup;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Registration)) return false;
        Registration that = (Registration) o;
        return id == that.id &&
                childId == that.childId &&
                eventId == that.eventId &&
                needsAccompaniment == that.needsAccompaniment &&
                Objects.equals(specialNeeds, that.specialNeeds) &&
                Objects.equals(dietaryRestrictions, that.dietaryRestrictions) &&
                Objects.equals(emergencyContact, that.emergencyContact) &&
                Objects.equals(assignedGroup, that.assignedGroup) &&
                Objects.equals(status, that.status);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, childId, eventId, specialNeeds, needsAccompaniment,
                dietaryRestrictions, emergencyContact, assignedGroup, status);
    }

    @Override
    public String toString() {
        return "Registration{" +
                "id=" + id +
                ", childId=" + childId +
                ", eventId=" + eventId +
                ", specialNeeds='" + specialNeeds + '\'' +
                ", needsAccompaniment=" + needsAccompaniment +
                ", status='" + status + '\'' +
                '}';
    }
}