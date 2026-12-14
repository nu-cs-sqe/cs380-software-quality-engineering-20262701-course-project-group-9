package domain;

import java.util.Collections;
import java.util.List;
import static domain.GameActionException.Reason.*;

/** Checks a chain of responses against the live hands before any card is spent. */
final class NopeResponses {
    private static final String NOPE = "Nope";
    private final List<Player> players;

    NopeResponses(List<Player> players) {
        this.players = players;
    }

    void validate(List<Integer> responses) {
        int[] remaining = new int[players.size()];
        for (int seat = 0; seat < players.size(); seat++) {
            remaining[seat] = Collections.frequency(players.get(seat).getHand(), NOPE);
        }
        for (Integer seat : responses) {
            if (seat == null || seat < 0 || seat >= players.size() || !players.get(seat).isAlive()) {
                throw new GameActionException(INVALID_RESPONDER);
            }
            if (remaining[seat]-- == 0) {
                throw new GameActionException(NO_NOPE);
            }
        }
    }

    List<String> remainingHand(int seat, List<Integer> responses) {
        List<String> hand = players.get(seat).getHand();
        for (int count = Collections.frequency(responses, seat); count > 0; count--) {
            hand.remove(NOPE);
        }
        return hand;
    }

    void spend(List<Integer> responses) {
        for (int seat : responses) {
            players.get(seat).spend(NOPE);
        }
    }
}
