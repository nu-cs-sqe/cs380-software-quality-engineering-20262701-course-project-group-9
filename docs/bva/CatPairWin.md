# Winning with Cat Pair

Isaiah proposed this rule on December 1 and Austin agreed on December 2. Two successful Cat Pair transfers by the same player win the game.

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| CW01 | `catPair`, `getWinner` | Zero prior steals. The target holds two cards. | The first transfer succeeds and play continues. | [samePlayerMayWinOnOneTurnAndNoFurtherActionIsAllowed](../../src/test/java/domain/CatPairWinTest.java#L17) |
| CW02 | `declareCatPair`, `resolve`, `getWinner` | Two players have one steal each across different turns. | Only the player who completes a second transfer wins. | [separatePlayersKeepTheirOwnStealsAcrossTurns](../../src/test/java/domain/CatPairWinTest.java#L32) |
| CW03 | `catPair`, `getWinner`, `draw` | A player has two pairs and plays both in one turn. | The second transfer ends the game with both players alive. A subsequent draw is blocked. | [samePlayerMayWinOnOneTurnAndNoFurtherActionIsAllowed](../../src/test/java/domain/CatPairWinTest.java#L17) |
| CW04 | `declareCatPair`, `resolve`, `getWinner` | One prior steal, then a canceled pair and a successful pair. | Cancellation neither adds nor removes credit. The later transfer wins. | [canceledPairDoesNotAdvanceOrEraseEarlierCredit](../../src/test/java/domain/CatPairWinTest.java#L49) |
| CW05 | `declareCatPair`, `resolve`, `getWinner` | A pair resolves after a Nope and counter-Nope. A gift remains. | The transferred card earns one steal. A second successful pair wins. | [counterNopeCountsTheActualTransferOnlyOnce](../../src/test/java/domain/CatPairWinTest.java#L61) |
| CW06 | `declareCatPair`, `resolve`, `getWinner` | One prior steal. The target spends their last card responding. | A restored pair returns no stolen card and earns no win. | [restoredPairAgainstAnEmptyHandEarnsNoSteal](../../src/test/java/domain/CatPairWinTest.java#L70) |
| CW07 | `catPair`, `favor`, `getWinner` | An invalid self-targeted pair, then a Favor transfer and one legitimate pair. | Only the legitimate pair counts. There is no winner yet. | [invalidPairsAndFavorDoNotCount](../../src/test/java/domain/CatPairWinTest.java#L79) |
| CW08 | `availableCatPairs`, `catPairTargets`, `catPair`, `resolve` | A winning pair has resolved. Query choices, play again or replay it. | Each attempt raises ACTION_BLOCKED. | [winningBlocksCatPairChoicesAndAReplayOfTheWinningAction](../../src/test/java/domain/CatPairWinTest.java#L88) |
| CW09 | `Game`, `catPair`, `getWinner` | Start two games from the same player list. | Each game requires two fresh steals to win. | [newGameWithTheSamePlayersStartsWithZeroSteals](../../src/test/java/domain/CatPairWinTest.java#L104) |
| CW10 | `draw`, `getWinner` | The actor has one steal and draws an undefused kitten. | The other player wins as sole survivor. | [eliminationCanStillAwardTheWinToTheOtherPlayer](../../src/test/java/domain/CatPairWinTest.java#L117) |
| CW11 | `wonByCatPair`, `ConsoleGame.play` | The second transfer succeeds in either English or Spanish. | The private reveal clears before the winner announcement. The next command stays unread. | [winningPairClearsPrivateRevealThenAnnouncesWinnerAndStops](../../src/test/java/ui/LanguageSelectionTest.java#L133) |
