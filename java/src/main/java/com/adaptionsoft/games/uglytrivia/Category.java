package com.adaptionsoft.games.uglytrivia;

public enum Category {
    POP("Pop"),
    SCIENCE("Science"),
    SPORTS("Sports"),
    ROCK("Rock");

    private final String label;

    Category(String label) { this.label = label; }

    public static Category forPlace(int place) {
        return values()[place % values().length];
    }

    @Override
    public String toString() { return label; }
}