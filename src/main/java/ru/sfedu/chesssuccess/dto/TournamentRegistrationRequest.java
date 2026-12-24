package ru.sfedu.chesssuccess.dto; // 1

import java.util.Objects; // 2

public class TournamentRegistrationRequest { // 3

    private String childFullName; // 4
    private String eventTitle; // 5
    private String parentPhone; // 6
    private String specialNeeds; // 7
    private boolean needsAccompaniment; // 8

    public TournamentRegistrationRequest() { // 9
    }

    public String getChildFullName() { // 10
        return childFullName;
    }

    public void setChildFullName(String childFullName) { // 11
        this.childFullName = childFullName;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public String getSpecialNeeds() {
        return specialNeeds;
    }

    public void setSpecialNeeds(String specialNeeds) {
        this.specialNeeds = specialNeeds;
    }

    public boolean isNeedsAccompaniment() { // 12
        return needsAccompaniment;
    }

    public void setNeedsAccompaniment(boolean needsAccompaniment) {
        this.needsAccompaniment = needsAccompaniment;
    }

    @Override
    public boolean equals(Object o) { // 13
        if (this == o) return true;
        if (!(o instanceof TournamentRegistrationRequest)) return false;
        TournamentRegistrationRequest that = (TournamentRegistrationRequest) o;
        return needsAccompaniment == that.needsAccompaniment &&
                Objects.equals(childFullName, that.childFullName) &&
                Objects.equals(eventTitle, that.eventTitle) &&
                Objects.equals(parentPhone, that.parentPhone) &&
                Objects.equals(specialNeeds, that.specialNeeds);
    }

    @Override
    public int hashCode() { // 14
        return Objects.hash(childFullName, eventTitle, parentPhone, specialNeeds, needsAccompaniment);
    }
}