package com.example.ticket.model;

public enum PriorityType {
    URGENT,
    HIGH,
    LOW;

    public String label() {
        return switch (this) {
            case URGENT -> "Urgent";
            case HIGH -> "High Priority";
            case LOW -> "Low Priority";
        };
    }
}