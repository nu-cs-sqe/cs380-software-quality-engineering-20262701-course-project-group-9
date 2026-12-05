# DeckSetup

[Original case design](../deck-setup-bva.md)

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| DS01 | `DeckSetup` | Null input list. | Throw IllegalArgumentException. | [nullDeckShouldBeRejected](../../src/test/java/domain/DeckSetupTest.java#L16) |
| DS02 | `DeckSetup`, `getCards` | Empty deck, one card, two distinct cards or two copies. | Return the supplied sequence, preserving size and duplicates. | [emptyDeckShouldBeAccepted](../../src/test/java/domain/DeckSetupTest.java#L22), [singleCardShouldBeAccepted](../../src/test/java/domain/DeckSetupTest.java#L28), [twoCardsShouldBeAccepted](../../src/test/java/domain/DeckSetupTest.java#L36), [duplicateCardsShouldBePreserved](../../src/test/java/domain/DeckSetupTest.java#L44) |
| DS03 | `DeckSetup` | Null, empty or whitespace-only card among valid entries. | Throw IllegalArgumentException. | [nullCardShouldBeRejected](../../src/test/java/domain/DeckSetupTest.java#L55), [emptyCardNameShouldBeRejected](../../src/test/java/domain/DeckSetupTest.java#L64), [whitespaceOnlyCardNameShouldBeRejected](../../src/test/java/domain/DeckSetupTest.java#L73) |
| DS04 | `DeckSetup`, `getCards` | Three ordered cards. Mutate the original list or the returned list. | Stored order and contents are preserved. | [cardOrderShouldBePreserved](../../src/test/java/domain/DeckSetupTest.java#L82), [modifyingOriginalListShouldNotChangeDeck](../../src/test/java/domain/DeckSetupTest.java#L94), [modifyingReturnedListShouldNotChangeDeck](../../src/test/java/domain/DeckSetupTest.java#L106) |
