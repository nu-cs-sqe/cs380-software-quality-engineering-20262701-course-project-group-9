
package domain;

public final class PlayerSetup {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;

    private final int playerCount;

    public PlayerSetup(int playerCount) {
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                "Player count must be between " + MIN_PLAYERS + " and " + MAX_PLAYERS
            );
        }

        this.playerCount = playerCount;
    }

    public int getPlayerCount() {
        return playerCount;
    }
}
