package com.app.quantitymeasurement.model;

public enum OperationType {
    COMPARE,
    CONVERT,
    ADD,
    SUBTRACT,
    DIVIDE;

    // the name shown in answers and messages, for example "add"
    public String label() {
        return name().toLowerCase();
    }
}
