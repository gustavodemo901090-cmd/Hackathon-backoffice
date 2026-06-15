package br.edu.unialfa.model;

import java.time.Instant;

public abstract class EntidadeBase {

    private int id;
    private Instant createdAt;
    private Instant updatedAt;

    public EntidadeBase() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public EntidadeBase(int id) {
        this.id = id;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
