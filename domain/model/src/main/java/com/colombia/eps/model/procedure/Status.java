package com.colombia.eps.model.procedure;

public enum Status {
    SCHEDULED,
    NOT_ATTENDED,
    ATTENDED,
    CANCELLED,
    REQUIRED;

    @Override
    public String toString() {
        return this.name();
    }
}
