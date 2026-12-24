package ru.sfedu.chesssuccess.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Достижение ребёнка (спортивное или психологическое) для электронного портфолио.
 */
public class Achievement {

    private long id;
    private long childId;
    private String type;
    private String description;
    private LocalDate achievementDate;
    private String documentLink;
    private String level;
    private String verifiedBy;

    public Achievement() {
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getAchievementDate() {
        return achievementDate;
    }

    public void setAchievementDate(LocalDate achievementDate) {
        this.achievementDate = achievementDate;
    }

    public String getDocumentLink() {
        return documentLink;
    }

    public void setDocumentLink(String documentLink) {
        this.documentLink = documentLink;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Achievement)) return false;
        Achievement that = (Achievement) o;
        return id == that.id &&
                childId == that.childId &&
                Objects.equals(type, that.type) &&
                Objects.equals(description, that.description) &&
                Objects.equals(level, that.level);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, childId, type, description, level);
    }

    @Override
    public String toString() {
        return "Achievement{" +
                "id=" + id +
                ", childId=" + childId +
                ", type='" + type + '\'' +
                ", level='" + level + '\'' +
                '}';
    }
}