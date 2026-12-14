package domain;

import java.util.List;

/** Tracks the active seat and the turns owed by that player. */
final class TurnOrder {
    private static final int NORMAL_TURNS = 1;
    private static final int ATTACK_TURNS = 2;

    private final List<Player> players;
    private int seat;
    private int remaining = NORMAL_TURNS;
    private boolean underAttack;

    TurnOrder(List<Player> players, int start) {
        this.players = players;
        seat = start;
    }

    Player current() {
        return players.get(seat);
    }

    int remaining() {
        return remaining;
    }

    void attack() {
        // One owed turn can still be part of a previous Attack.
        remaining = underAttack ? remaining + ATTACK_TURNS : ATTACK_TURNS;
        underAttack = true;
        advance();
    }

    void finishTurn() {
        if (current().isAlive() && remaining > NORMAL_TURNS) {
            remaining--;
            return;
        }
        remaining = NORMAL_TURNS;
        underAttack = false;
        advance();
    }

    private void advance() {
        do {
            seat = (seat + 1) % players.size();
        } while (!current().isAlive());
    }
}
