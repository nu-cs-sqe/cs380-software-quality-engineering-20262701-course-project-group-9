# TurnInitialization BVA

Player IDs are zero-based indices shared with the setup coordinator.

| ID | Method | State/input | Expected output | Implemented |
|---|---|---|---|---|
| TI01 | constructor, getTurnOrder, getCurrentPlayerIndex | 2, 3 or 4 players; start 0 | Order 0..count-1, current 0 | [initializesExactOrderAndCurrentPlayer](../../src/test/java/domain/TurnInitializationTest.java#L18) |
| TI02 | constructor | Counts -1, 0, 1, 5 or 6; start 0 | IllegalArgumentException | [rejectsInvalidPlayerCounts](../../src/test/java/domain/TurnInitializationTest.java#L37) |
| TI03 | constructor | Count Integer.MIN_VALUE or Integer.MAX_VALUE | IllegalArgumentException | [rejectsInvalidPlayerCounts](../../src/test/java/domain/TurnInitializationTest.java#L37) |
| TI04 | constructor, both getters | Counts 2..4; start count-1 | Last index first, followed by 0..count-2 | [initializesExactOrderAndCurrentPlayer](../../src/test/java/domain/TurnInitializationTest.java#L18) |
| TI05 | constructor, both getters | 4 players; start 2 | [2,3,0,1], current 2 | [initializesExactOrderAndCurrentPlayer](../../src/test/java/domain/TurnInitializationTest.java#L18) |
| TI06 | constructor | 2 or 4 players; start -1 or count | IllegalArgumentException | [rejectsInvalidStartingPlayer](../../src/test/java/domain/TurnInitializationTest.java#L43) |
| TI07 | constructor | 4 players; start Integer.MIN_VALUE or Integer.MAX_VALUE | IllegalArgumentException | [rejectsInvalidStartingPlayer](../../src/test/java/domain/TurnInitializationTest.java#L43) |
| TI08 | getTurnOrder, getCurrentPlayerIndex | Modify and clear a returned order | Stored order/current unchanged | [returnedOrderCannotChangeStoredOrderOrCurrentPlayer](../../src/test/java/domain/TurnInitializationTest.java#L48) |
| TI09 | both getters | Two instances with different starts | Independent order/current | [separateGamesKeepIndependentOrders](../../src/test/java/domain/TurnInitializationTest.java#L58) |

Valid cases also check exact order and size, which establishes that every player appears once. Invalid-start cases keep the player count valid to isolate the starting-index boundary. Tests use real PlayerSetup because it is a small deterministic value validator; mocking is unnecessary.
