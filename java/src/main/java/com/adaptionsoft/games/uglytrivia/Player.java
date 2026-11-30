package com.adaptionsoft.games.uglytrivia;

class Player {

    private static final int BOARD_SIZE = 12;
    private final String name;
    private int place = 0;
    private int purse = 0;
    private boolean inPenaltyBox = false;

    Player(String name) { this.name = name; }

    String getName()         { return name; }
    int getPlace()           { return place; }
    int getPurse()           { return purse; }
    boolean isInPenaltyBox() { return inPenaltyBox; }

    void move(int roll) { place = (place + roll) % BOARD_SIZE; }
    void addCoin()                     { purse++; }
    void sendToPenaltyBox()            { inPenaltyBox = true; }

    @Override public String toString() { return name; }   // keeps "players.get(i) + ..." output identical
}