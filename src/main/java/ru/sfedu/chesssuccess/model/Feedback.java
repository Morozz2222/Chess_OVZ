package ru.sfedu.chesssuccess.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Отзыв о тренере, психологе или мероприятии (поддерживает анонимность и медиавложения).
 */
public class Feedback {

    private long id;
    private long targetPersonId;
    private String authorName;
    private String reviewText;
    private int rating;
    private LocalDateTime feedbackDate;
    private boolean isAnonymous;
    private String responseText;
    private String sourcePlatform;
    private String mediaAttachmentLink;

    public Feedback() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getTargetPersonId() {
        return targetPersonId;
    }

    public void setTargetPersonId(long targetPersonId) {
        this.targetPersonId = targetPersonId;
    }

    public String getAuthorName() {
        return isAnonymous ? "Анонимный пользователь" : authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public LocalDateTime getFeedbackDate() {
        return feedbackDate;
    }

    public void setFeedbackDate(LocalDateTime feedbackDate) {
        this.feedbackDate = feedbackDate;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean anonymous) {
        isAnonymous = anonymous;
    }

    public String getResponseText() {
        return responseText;
    }

    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    public String getSourcePlatform() {
        return sourcePlatform;
    }

    public void setSourcePlatform(String sourcePlatform) {
        this.sourcePlatform = sourcePlatform;
    }

    public String getMediaAttachmentLink() {
        return mediaAttachmentLink;
    }

    public void setMediaAttachmentLink(String mediaAttachmentLink) {
        this.mediaAttachmentLink = mediaAttachmentLink;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Feedback)) return false;
        Feedback feedback = (Feedback) o;
        return id == feedback.id &&
                targetPersonId == feedback.targetPersonId &&
                rating == feedback.rating &&
                isAnonymous == feedback.isAnonymous &&
                Objects.equals(reviewText, feedback.reviewText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, targetPersonId, reviewText, rating, isAnonymous);
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "id=" + id +
                ", targetPersonId=" + targetPersonId +
                ", rating=" + rating +
                ", isAnonymous=" + isAnonymous +
                '}';
    }
}