package domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class WinCondition {

    private final List<Player> players;
    private final Set<Player> playersWithPriorSteal = new HashSet<>();
    private Player catPairWinner;

    public WinCondition(List<Player> players) {
        this.players = new ArrayList<>(players);
    }

    void recordCatPairSteal(Player actor) {
        if (!playersWithPriorSteal.add(actor)) {
            catPairWinner = actor;
        }
    }

    boolean wonByCatPair() {
        return catPairWinner != null;
    }

    public boolean isGameOver() {
        return getWinner().isPresent();
    }

    public Optional<Player> getWinner() {
        if (wonByCatPair()) {
            return Optional.of(catPairWinner);
        }
        Player survivor = null;
        for (Player player : players) {
            if (player.isAlive()) {
                if (survivor != null) {
                    return Optional.empty();
                }
                survivor = player;
            }
        }
        return Optional.ofNullable(survivor);
    }
}
