# PlayerInitializer BVA

| ID | Public methods | State/input | Expected | Implemented |
| --- | --- | --- | --- | --- |
| PI01 | constructor | Counts 1,5 | IllegalArgumentException | [onePlayerShouldBeRejected](../../src/test/java/domain/PlayerInitializerTest.java#L22), [fivePlayersShouldBeRejected](../../src/test/java/domain/PlayerInitializerTest.java#L29) |
| PI02 | constructor, getPlayers() | Counts 2,3,4 with matching names | Exactly N ordered players | [twoPlayersShouldBeCreated](../../src/test/java/domain/PlayerInitializerTest.java#L13), [threePlayersShouldBeCreated](../../src/test/java/domain/PlayerInitializerTest.java#L84), [fourPlayersShouldBeCreated](../../src/test/java/domain/PlayerInitializerTest.java#L89) |
| PI03 | constructor, getPlayers() | Two distinct names | IDs 0/1; names in order; alive; empty hands | [playerIdsShouldBeUnique](../../src/test/java/domain/PlayerInitializerTest.java#L38), [playerNamesShouldPreserveOrder](../../src/test/java/domain/PlayerInitializerTest.java#L50), [playersShouldStartAlive](../../src/test/java/domain/PlayerInitializerTest.java#L62), [playersShouldStartWithEmptyHands](../../src/test/java/domain/PlayerInitializerTest.java#L73) |
| PI04 | constructor | Count 2 with one name | IllegalArgumentException | [mismatchedNameCountShouldBeRejected](../../src/test/java/domain/PlayerInitializerTest.java#L110) |
| PI05 | constructor, getPlayers() | Padded and empty names; clear source list | Trimmed/default names retained internally | [namesShouldBeNormalizedAndCopied](../../src/test/java/domain/PlayerInitializerTest.java#L101) |
| PI06 | getPlayers() | Clear returned player list | Stored player list unchanged | [returnedPlayerListShouldNotChangeInitializer](../../src/test/java/domain/PlayerInitializerTest.java#L94) |

All cases are in PlayerInitializerTest. See [original analysis](../player-initialization-bva.md) for history. Austin's test-first account is documented in PR #8; original tests and implementation share a commit. Later review-time tests are regression additions.
