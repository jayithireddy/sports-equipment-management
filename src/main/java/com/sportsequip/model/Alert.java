package com.sportsequip.model;

public class Alert {

    public enum Type { LOW_STOCK, DAMAGED }

    private final Type type;
    private final String message;

    public Alert(Type type, String message) {
        this.type = type;
        this.message = message;
    }

    public Type getType() { return type; }
    public String getMessage() { return message; }
}
