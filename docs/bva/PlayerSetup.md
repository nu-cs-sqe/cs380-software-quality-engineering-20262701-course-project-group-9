# PlayerSetup

The accepted game size is 2–4 players, inclusive. [Original case design](../player-setup-bva.md)

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| PS01 | `PlayerSetup` | −1, 0 or 1 player. | Throw IllegalArgumentException. | [negativePlayersShouldBeRejected](../../src/test/java/domain/PlayerSetupTest.java#L38), [zeroPlayersShouldBeRejected](../../src/test/java/domain/PlayerSetupTest.java#L32), [onePlayerShouldBeRejected](../../src/test/java/domain/PlayerSetupTest.java#L10) |
| PS02 | `PlayerSetup`, `getPlayerCount` | 2, 3 or 4 players. | Return the supplied count. | [twoPlayersShouldBeAccepted](../../src/test/java/domain/PlayerSetupTest.java#L16), [threePlayersShouldBeAccepted](../../src/test/java/domain/PlayerSetupTest.java#L44), [fourPlayersShouldBeAccepted](../../src/test/java/domain/PlayerSetupTest.java#L50) |
| PS03 | `PlayerSetup` | 5 or 6 players. | Throw IllegalArgumentException. | [fivePlayersShouldBeRejected](../../src/test/java/domain/PlayerSetupTest.java#L22), [sixPlayersShouldBeRejected](../../src/test/java/domain/PlayerSetupTest.java#L27) |
