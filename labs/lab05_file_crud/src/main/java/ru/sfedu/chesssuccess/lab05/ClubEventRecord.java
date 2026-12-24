package ru.sfedu.chesssuccess.lab05;

public class ClubEventRecord {

    private long id;
    private String title;
    private String format;

    public ClubEventRecord() {
    }

    public ClubEventRecord(long id, String title, String format) {
        this.id = id;
        this.title = title;
        this.format = format;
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

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
}
