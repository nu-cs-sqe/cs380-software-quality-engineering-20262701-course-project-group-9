# Command-line setup and turns

The console uses GameSetup for dealing and Game for all turn and winner decisions. Players enter seat numbers starting at 1. Reinsertion positions start at 0 (the top of the remaining pile).

The executable entry point reads UTF-8 from standard input. Starting in Spanish with two players, an accented name and the last seat selected must reach that player’s first prompt. EOF then exits. [launcherStartsASpanishGameAtTheSelectedSeat](../../src/test/java/ui/MainTest.java#L16).

| ID | Method(s) | Input or state | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| UI01 | `ConsoleGame.start` | Player count 1, 5, or text | Explain the range and ask again | [startsTwoPlayerGameAfterBadCountsAndSeats](../../src/test/java/ui/ConsoleGameTest.java#L214) |
| UI02 | `ConsoleGame.start` | Player count 2 or 4 | Collect one name per seat; an empty name uses the domain default | [startsTwoPlayerGameAfterBadCountsAndSeats](../../src/test/java/ui/ConsoleGameTest.java#L214), [startsAtTheLastOfFourSeats](../../src/test/java/ui/ConsoleGameTest.java#L222) |
| UI03 | `ConsoleGame.start` | First player 0 or N+1, then 1 or N | Reject the invalid seats and start at the selected valid seat | [startsTwoPlayerGameAfterBadCountsAndSeats](../../src/test/java/ui/ConsoleGameTest.java#L214), [startsAtTheLastOfFourSeats](../../src/test/java/ui/ConsoleGameTest.java#L222) |
| UI04 | `ConsoleGame.play` | Unknown command or Skip without a Skip card | Same player keeps the turn; no card is drawn | [invalidCommandsAndHandLeaveTheTurnAvailableForDraw](../../src/test/java/ui/ConsoleGameTest.java#L172) |
| UI05 | `ConsoleGame.play` | Hand command, then ordinary draw | Show only the current hand on request; drawing advances once | [invalidCommandsAndHandLeaveTheTurnAvailableForDraw](../../src/test/java/ui/ConsoleGameTest.java#L172) |
| UI06 | `ConsoleGame.play` | A plays Skip, B draws an undefused kitten | Consume A's Skip, eliminate B, announce A once, stop reading | [skipThenKittenAnnouncesTheWinnerAndStopsReading](../../src/test/java/ui/ConsoleGameTest.java#L156) |
| UI07 | `ConsoleGame.play` | Kitten drawn with Defuse | Request a position; reject non-numbers, -1 and size+1; accept 0 and size | [defuseAcceptsEitherEndAfterRejectingInvalidPositions](../../src/test/java/ui/ConsoleGameTest.java#L190) |
| UI08 | `ConsoleGame.start`, `ConsoleGame.play` | End of input during setup, a turn, or reinsertion | Stop at the interrupted prompt. During name entry, leave the last name prompt as the final line. | [endOfInputAtNumericSetupPromptsStopsBeforeFirstTurn](../../src/test/java/ui/ConsoleGameTest.java#L229), [endOfInputDuringNamesDoesNotStartAGame](../../src/test/java/ui/ConsoleGameTest.java#L239), [endOfInputDuringDefusePreservesThePendingDecision](../../src/test/java/ui/ConsoleGameTest.java#L205) |
| UI09 | `ConsoleGame.play` | Inspect a hand, then draw or play an action with a Nope window | Keep the hand visible while its owner chooses their next command. Erase the private display and restore the public screen before the next player or responder sees it. | [handStaysPrivateThroughTheNextCommand](../../src/test/java/ui/ConsolePrivacyTest.java#L64) |
| UI10 | `ConsoleGame.play` | Draw a kitten with Defuse, type an invalid position followed by a valid position | Keep both echoed entries private. Restore the public screen before the next turn and reinsert the kitten at the selected position. | [reinsertionAndItsRetryStayPrivate](../../src/test/java/ui/ConsolePrivacyTest.java#L81) |
| UI11 | `ConsoleGame.play` | Input ends or fails while viewing a hand or selecting a reinsertion position | Erase the private display, restore the public screen and leave the pending move unplayed. | [interruptedPrivateInputRestoresTheScreen](../../src/test/java/ui/ConsolePrivacyTest.java#L95) |

The integration tests use the real setup and turn logic. Fixed decks keep draw and Defuse scenarios repeatable. Related card and language cases are in the [index](index.md).
