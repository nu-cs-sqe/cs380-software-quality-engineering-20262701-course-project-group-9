# Exploding Kittens

[![Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/actions/workflows/build.yml)

## Current team

- Hanwen (Austin) Liu
- Isaiah Hashimoto

## Dependencies
- JDK 11
- JUnit 5.10
- Gradle 8.10

## Exceptions
### Code Coverage
The December 14 follow-up passed all 303 tests. JaCoCo covered all 365 complexity units, 325 branches and 796 lines. [Verification results](docs/quality-tools.md#post-review-verification)
### Mutation Testing
PIT killed all 493 mutants in the configured scope. [Mutation scope and results](docs/quality-tools.md#post-review-verification)
### Team scope and card contributions

Course staff approved Isaiah Hashimoto and Hanwen (Austin) Liu continuing as a two-person team after a teammate withdrew. The table links the merged implementations of three existing cards and one original card per person.

| Teammate | Existing cards | Original card |
| --- | --- | --- |
| Isaiah Hashimoto | [Skip and Defuse](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commit/4bdf17a0f9886054a1821ef0179e64af090149e1), [Favor](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/22) | [Soundcheck](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/25) |
| Hanwen (Austin) Liu | [See the Future and Shuffle](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/23), [Attack](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/36) | [Second Chance](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/35) |

Austin also implemented [playing a Cat Pair to steal a card](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/37). Isaiah implemented the [win after two successful steals](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/41). [Scope discussion](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/34)

Hanwen (Austin) Liu implemented the [Nope response system in PR #40](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/40).

## Play locally

Run `./gradlew -q run --console=plain` with JDK 11. At the language menu, press Enter for English (`1` or `en`) or choose Spanish (`2` or `es`). Enter the player count (2–4), a name for each seat, and the first seat number. On your turn, `hand` shows your cards, `draw` draws a card, and `skip` spends a Skip. With `favor`, choose an opponent and pass them the keyboard. They press Enter, pick the card to give you, and pass the keyboard back. You can then play another card or draw. If you draw a kitten with Defuse, enter its new position. Position 0 is the top of the pile. In a terminal with alternate-screen support, your hand and typed reinsertion position are hidden before the next player takes the keyboard.

Play `soundcheck` to announce how many Exploding Kittens are among the next five cards. If fewer than five remain, count the remaining pile. Everyone hears the count and the player who used the card keeps the turn. The game adds four Favors, one Soundcheck and one Second Chance to the 42-card Canvas deck. Each player receives a Defuse plus five cards. Spare Defuses can appear in those five cards. With `future`, privately preview up to two cards in draw order. With `shuffle`, shuffle the remaining pile. Both commands require the matching card.

**Playing Nope.** When a player declares Attack, Skip, Shuffle, See the Future, Favor, Second Chance, Soundcheck, or a Cat Pair, the game opens a response window before the action takes effect. Each living player, including the player who declared the action, gets a prompt in seat order. Press Enter to pass, or enter `nope` (`ni hablar` in Spanish) to play a Nope from your hand. Each Nope resets the pass count. The window closes once every living player passes in succession.

An odd number of Nopes cancels the action. An even number, including zero, lets it take effect. Drawing a card, revealing an Exploding Kitten, and using Defuse cannot be canceled. You can play Nope only during a response window.

**How to win.** Be the last player standing or be the first to steal two cards with Cat Pair. Play two identical cat cards with `pair` and choose an opponent. The steals may happen on different turns. A canceled pair or a pair that takes no card earns no credit.

**Cómo ganar.** Gana quien quede en pie al final o quien primero robe dos cartas jugando pares de gatos. Usa `par` con dos cartas de gato iguales y elige a un oponente. Puedes completar los robos en turnos distintos. Un par cancelado o que no consiga una carta no cuenta.

| Action | English | Español |
| --- | --- | --- |
| Show your hand | `hand` | `mano` |
| Draw | `draw` | `robar` |
| Skip | `skip` | `saltar` |
| See the Future | `future` | `futuro` |
| Shuffle | `shuffle` | `barajar` |
| Favor | `favor` | `favor` |
| Attack | `attack` | `atacar` |
| Play a matching cat pair | `pair` | `par` |
| Soundcheck | `soundcheck` | `sonido` |
| Second Chance | `second` | `segunda` |
| Nope (during a response window) | `nope` | `ni hablar` |

See the [translation guide](docs/design/i18n-plan.md) to add another language.

## Quality checks

Run `./gradlew clean build qualityCheck --continue`. See [quality tools](docs/quality-tools.md) for tasks, reports, and the verified baseline.

## Project documentation

See the [documentation index](docs/README.md) and [weekly report](docs/weekly-report/report.md).
