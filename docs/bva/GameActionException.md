# GameActionException

The game exposes a typed failure reason to the interface. Each test catches the exception raised by a public game operation and compares the result of `getReason()` with the expected enum value.

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| GE01 | `getReason` | A Skip response lists a missing Nope or repeats a seat with only one copy. | NO_NOPE. Neither hand changes. | [invalidResponseChainsAreAtomicAndCanBeRetried](../../src/test/java/domain/NopeTest.java#L45) |
| GE02 | `getReason` | A response seat is null, negative, beyond the last seat, or eliminated. | INVALID_RESPONDER. The response spends no cards. | [invalidResponseChainsAreAtomicAndCanBeRetried](../../src/test/java/domain/NopeTest.java#L45), [eliminatedPlayerCannotRespondEvenWithNope](../../src/test/java/domain/NopeTest.java#L63) |
| GE03 | `getReason` | Replay a resolved declaration. | STALE_ACTION. | [invalidResponseChainsAreAtomicAndCanBeRetried](../../src/test/java/domain/NopeTest.java#L45) |
| GE04 | `getReason` | Declare an untargeted Favor, a missing Attack, Second Chance on an empty pile, an incomplete pair, a self-targeted Favor, or an invalid gift index. | The corresponding reasons are INVALID_ACTION, NO_ATTACK, EMPTY_PILE, NEED_PAIR, INVALID_TARGET and INVALID_CARD. | [rejectsInvalidDeclarationsBeforeResponses](../../src/test/java/domain/NopeTest.java#L77) |
| GE05 | `getReason` | Attempt Attack during kitten reinsertion. | ACTION_BLOCKED. The active player retains both cards. | [attackMustWaitForKittenReinsertion](../../src/test/java/domain/AttackTest.java#L180) |
