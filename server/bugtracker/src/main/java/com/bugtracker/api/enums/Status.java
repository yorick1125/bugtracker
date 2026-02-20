package com.bugtracker.api.enums;

public enum Status {
    BACKLOG("Backlog"),
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    IN_REVIEW("In Review"),
    QA("Testing"),
    DONE("Done"),
    WONT_FIX("Won't Fix");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}