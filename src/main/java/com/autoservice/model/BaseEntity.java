package com.autoservice.model;

// Baza pentru toate entitatile - demonstrare mostenire
public abstract class BaseEntity {
    protected int id;

    public BaseEntity() {}

    public BaseEntity(int id) {
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Polimorfism - fiecare entitate implementeaza propria varianta
    public abstract String getDisplayName();

    @Override
    public String toString() {
        return getDisplayName();
    }
}
