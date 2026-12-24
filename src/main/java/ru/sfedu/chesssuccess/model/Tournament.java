package ru.sfedu.chesssuccess.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Сущность шахматного турнира (наследуется от BaseEvent).
 */
public class Tournament extends BaseEvent {

    private String format;
    private double prizePool;
    private int rshfRating;
    private String pairingSystem;
    private String chiefArbiter;
    private int roundsCount;

    public Tournament() {
    }

    public Tournament(long id, String title, String location, LocalDateTime eventDate,
                      String description, boolean isOnline, int durationDays, String organizerName,
                      String format, double prizePool, int rshfRating,
                      String pairingSystem, String chiefArbiter, int roundsCount) {
        super(id, title, location, eventDate, description, isOnline, durationDays, organizerName);
        this.format = format;
        this.prizePool = prizePool;
        this.rshfRating = rshfRating;
        this.pairingSystem = pairingSystem;
        this.chiefArbiter = chiefArbiter;
        this.roundsCount = roundsCount;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public double getPrizePool() {
        return prizePool;
    }

    public void setPrizePool(double prizePool) {
        this.prizePool = prizePool;
    }

    public int getRshfRating() {
        return rshfRating;
    }

    public void setRshfRating(int rshfRating) {
        this.rshfRating = rshfRating;
    }

    public String getPairingSystem() {
        return pairingSystem;
    }

    public void setPairingSystem(String pairingSystem) {
        this.pairingSystem = pairingSystem;
    }

    public String getChiefArbiter() {
        return chiefArbiter;
    }

    public void setChiefArbiter(String chiefArbiter) {
        this.chiefArbiter = chiefArbiter;
    }

    public int getRoundsCount() {
        return roundsCount;
    }

    public void setRoundsCount(int roundsCount) {
        this.roundsCount = roundsCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tournament)) return false;
        if (!super.equals(o)) return false;
        Tournament that = (Tournament) o;
        return Double.compare(that.prizePool, prizePool) == 0 &&
                rshfRating == that.rshfRating &&
                roundsCount == that.roundsCount &&
                Objects.equals(format, that.format) &&
                Objects.equals(pairingSystem, that.pairingSystem) &&
                Objects.equals(chiefArbiter, that.chiefArbiter);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), format, prizePool, rshfRating,
                pairingSystem, chiefArbiter, roundsCount);
    }

    @Override
    public String toString() {
        return "Tournament{" +
                "id=" + getId() +
                ", title='" + getTitle() + '\'' +
                ", format='" + format + '\'' +
                ", roundsCount=" + roundsCount +
                '}';
    }
}