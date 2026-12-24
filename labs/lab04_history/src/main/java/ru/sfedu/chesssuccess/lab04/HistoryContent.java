package ru.sfedu.chesssuccess.lab04;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

// Снимок состояния сущности после операции для разбора истории изменений
public class HistoryContent {

    private String id = UUID.randomUUID().toString();
    private String className;
    private Instant createdDate = Instant.now();
    private String actor = "system";
    private String methodName;
    private Map<String, Object> object = new LinkedHashMap<>();
    private HistoryStatus status = HistoryStatus.SUCCESS;

    public HistoryContent() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public Map<String, Object> getObject() {
        return object;
    }

    public void setObject(Map<String, Object> object) {
        this.object = object;
    }

    public HistoryStatus getStatus() {
        return status;
    }

    public void setStatus(HistoryStatus status) {
        this.status = status;
    }
}
