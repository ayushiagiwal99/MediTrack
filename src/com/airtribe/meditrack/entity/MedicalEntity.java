package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.Objects;

public abstract class MedicalEntity implements Cloneable {
    protected String id;
    protected final LocalDateTime createdAt;

    public MedicalEntity(String idPrefix) {
        this.id = IdGenerator.getInstance().nextId(idPrefix);
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getSummary() {
        return String.format("ID=%s, CreatedAt=%s", id, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MedicalEntity that = (MedicalEntity) o;
        return Objects.equals(id, that.id) && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, createdAt);
    }

    @Override
    public MedicalEntity clone() {
        try {
            return (MedicalEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloning failed for MedicalEntity", e);
        }
    }
}
