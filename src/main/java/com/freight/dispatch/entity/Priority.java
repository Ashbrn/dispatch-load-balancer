package com.freight.dispatch.entity;

public enum Priority {
    HIGH(0),
    MEDIUM(1),
    LOW(2);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
