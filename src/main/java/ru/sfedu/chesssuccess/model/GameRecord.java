package ru.sfedu.chesssuccess.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Запись сыгранной шахматной партии (включая импорт PGN с Lichess).
 */
public class GameRecord {

    private long id;
    private long childId;
    private Long tournamentId;
    private String pgn;
    private String result;
    private String opponentName;
    private LocalDateTime gameDate;
    private int movesCount;
    private String color;
    private String timeControl;
    private String arbiterSignature;

    public GameRecord() {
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

    public Long getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(Long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public String getPgn() {
        return pgn;
    }

    public void setPgn(String pgn) {
        this.pgn = pgn;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getOpponentName() {
        return opponentName;
    }

    public void setOpponentName(String opponentName) {
        this.opponentName = opponentName;
    }

    public LocalDateTime getGameDate() {
        return gameDate;
    }

    public void setGameDate(LocalDateTime gameDate) {
        this.gameDate = gameDate;
    }

    public int getMovesCount() {
        return movesCount;
    }

    public void setMovesCount(int movesCount) {
        this.movesCount = movesCount;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getTimeControl() {
        return timeControl;
    }

    public void setTimeControl(String timeControl) {
        this.timeControl = timeControl;
    }

    public String getArbiterSignature() {
        return arbiterSignature;
    }

    public void setArbiterSignature(String arbiterSignature) {
        this.arbiterSignature = arbiterSignature;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GameRecord)) return false;
        GameRecord that = (GameRecord) o;
        return id == that.id &&
                childId == that.childId &&
                movesCount == that.movesCount &&
                Objects.equals(tournamentId, that.tournamentId) &&
                Objects.equals(result, that.result) &&
                Objects.equals(opponentName, that.opponentName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, childId, tournamentId, result, opponentName, movesCount);
    }

    @Override
    public String toString() {
        return "GameRecord{" +
                "id=" + id +
                ", childId=" + childId +
                ", opponentName='" + opponentName + '\'' +
                ", result='" + result + '\'' +
                ", movesCount=" + movesCount +
                '}';
    }
}