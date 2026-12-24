package ru.sfedu.chesssuccess.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Конфиденциальная запись психолога по динамике адаптации и когнитивного развития ребёнка.
 */
public class PsychologistNote {

    private long id;
    private long childId;
    private long psychologistId;
    private LocalDateTime noteDate;
    private String noteText;
    private int moodLevel;
    private String recommendations;
    private String cognitiveTestResults;
    private String behavioralPatterns;
    private String nextSessionPlan;
    private boolean confidential;

    public PsychologistNote() {
        this.confidential = true;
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

    public long getPsychologistId() {
        return psychologistId;
    }

    public void setPsychologistId(long psychologistId) {
        this.psychologistId = psychologistId;
    }

    public LocalDateTime getNoteDate() {
        return noteDate;
    }

    public void setNoteDate(LocalDateTime noteDate) {
        this.noteDate = noteDate;
    }

    public String getNoteText() {
        return noteText;
    }

    public void setNoteText(String noteText) {
        this.noteText = noteText;
    }

    public int getMoodLevel() {
        return moodLevel;
    }

    public void setMoodLevel(int moodLevel) {
        this.moodLevel = moodLevel;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
    }

    public String getCognitiveTestResults() {
        return cognitiveTestResults;
    }

    public void setCognitiveTestResults(String cognitiveTestResults) {
        this.cognitiveTestResults = cognitiveTestResults;
    }

    public String getBehavioralPatterns() {
        return behavioralPatterns;
    }

    public void setBehavioralPatterns(String behavioralPatterns) {
        this.behavioralPatterns = behavioralPatterns;
    }

    public String getNextSessionPlan() {
        return nextSessionPlan;
    }

    public void setNextSessionPlan(String nextSessionPlan) {
        this.nextSessionPlan = nextSessionPlan;
    }

    public boolean isConfidential() {
        return confidential;
    }

    public void setConfidential(boolean confidential) {
        this.confidential = confidential;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PsychologistNote)) return false;
        PsychologistNote that = (PsychologistNote) o;
        return id == that.id &&
                childId == that.childId &&
                psychologistId == that.psychologistId &&
                moodLevel == that.moodLevel &&
                confidential == that.confidential &&
                Objects.equals(noteText, that.noteText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, childId, psychologistId, noteText, moodLevel, confidential);
    }

    @Override
    public String toString() {
        return "PsychologistNote{" +
                "id=" + id +
                ", childId=" + childId +
                ", psychologistId=" + psychologistId +
                ", moodLevel=" + moodLevel +
                ", confidential=" + confidential +
                '}';
    }
}