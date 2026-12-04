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
JaCoCo misses one branch and one line in `Game.PendingAction.execute`. Its switch handles all eight `Action` values. The default throws `AssertionError` if a future action is added without a handler. The public declarations cannot reach that arm with the current enum. [Coverage report](docs/quality-tools.md#gameplay-regressions-december-4-2026)
### Mutation Testing
N/A
### Others
N/A

## Play locally

Run `./gradlew -q run --console=plain` with JDK 11. At the language menu, press Enter for English (`1` or `en`) or choose Spanish (`2` or `es`). Enter the player count (2–4), a name for each seat, and the first seat number. On your turn, `hand` shows your cards, `draw` draws a card, and `skip` spends a Skip. With `favor`, choose an opponent and pass them the keyboard. They press Enter, pick the card to give you, and pass the keyboard back. You can then play another card or draw. If you draw a kitten with Defuse, enter its new position. Position 0 is the top of the pile.

Play `soundcheck` to announce how many Exploding Kittens are among the next five cards. If fewer than five remain, count the remaining pile. Everyone hears the count and the player who used the card keeps the turn. The game adds four Favors, one Soundcheck and one Second Chance to the 42-card Canvas deck. Each player receives a Defuse plus five cards. Spare Defuses can appear in those five cards. The `future` and `shuffle` commands are also available when you hold the matching cards.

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

See the [translation guide](docs/design/i18n-plan.md) to add another language.

## Quality checks

Run `./gradlew clean build qualityCheck --continue`. See [quality tools](docs/quality-tools.md) for tasks, reports, and the verified baseline.

## Project documentation

See the [documentation index](docs/README.md) and [weekly report](docs/weekly-report/report.md).
