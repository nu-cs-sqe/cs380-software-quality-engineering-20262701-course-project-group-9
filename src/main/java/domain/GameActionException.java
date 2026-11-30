package domain;

/** A rejected move with a stable reason for player-facing interfaces. */
public final class GameActionException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public enum Reason {
        EMPTY_PILE("Draw pile is empty"),
        NO_FAVOR("No Favor card"),
        NEED_PAIR("Need two matching cat cards"),
        NO_SOUNDCHECK("No Soundcheck card"),
        NO_SECOND("No Second Chance card"),
        NO_ATTACK("No Attack card"),
        NO_SKIP("No Skip card"),
        NO_FUTURE("No See the Future card"),
        NO_SHUFFLE("No Shuffle card"),
        NO_KITTEN("No kitten to reinsert"),
        ACTION_BLOCKED("Game finished or kitten needs reinsertion");

        private final String description;

        Reason(String description) {
            this.description = description;
        }
    }

    private final Reason reason;

    GameActionException(Reason reason) {
        super(reason.description);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
