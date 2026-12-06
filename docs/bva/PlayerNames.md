# PlayerNames

This class checks the supplied list length against the supplied count. The playable 2–4 limit belongs to [PlayerSetup](PlayerSetup.md). [Original case design](../player-names-bva.md)

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| PN01 | `PlayerNames`, `getNames` | Two ordinary names, or padded names in the same order. | Return the ordered names with surrounding whitespace removed. | [validNamesShouldBeStored](../../src/test/java/domain/PlayerNamesTest.java#L11), [namesShouldBeTrimmed](../../src/test/java/domain/PlayerNamesTest.java#L20) |
| PN02 | `PlayerNames`, `getNames` | First name is empty or whitespace only. | Use Player 1 as its default and retain the second name. | [emptyNameShouldUseDefault](../../src/test/java/domain/PlayerNamesTest.java#L29), [whitespaceNameShouldUseDefault](../../src/test/java/domain/PlayerNamesTest.java#L38) |
| PN03 | `PlayerNames`, `getNames` | Five names and a matching count. | The standalone class stores five names. | [fiveNamesShouldBeAccepted](../../src/test/java/domain/PlayerNamesTest.java#L47) |
| PN04 | `PlayerNames` | Two names for three seats or three names for two seats. | Throw IllegalArgumentException. | [tooFewNamesShouldBeRejected](../../src/test/java/domain/PlayerNamesTest.java#L55), [tooManyNamesShouldBeRejected](../../src/test/java/domain/PlayerNamesTest.java#L62) |
