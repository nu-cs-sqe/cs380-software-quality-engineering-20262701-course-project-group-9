# Quality tools

Run `./gradlew clean build qualityCheck --continue` with JDK 11.
The existing Build and test CI job runs the same checks on pull requests and
main pushes and uploads reports even when a check fails.

| Tool | Task | Report |
|---|---|---|
| JUnit | `test` | `build/reports/tests/test/index.html` |
| Checkstyle | `checkstyleMain checkstyleTest` | `build/reports/checkstyle/` |
| SpotBugs | `spotbugsMain spotbugsTest` | `build/reports/spotbugs/` |
| JaCoCo | `jacocoTestReport` | `build/reports/jacoco/test/html/index.html` |
| PIT | `pitest` | `build/reports/pitest/index.html` |

Checkstyle uses a project-specific subset of the Sun Java conventions in
`config/checkstyle/checkstyle.xml`. It enforces naming, braces, whitespace,
imports, 120-column lines, and basic correctness rules. Static wildcard imports
for JUnit assertions are allowed. Linters fail the build on reported violations;
no blanket exclusions or ignored failures are configured.

JaCoCo reports all compiled main classes. PIT targets the domain classes, `ui.ConsoleGame`, `ui.ConsolePrompts` and `ui.Messages`. It runs the domain and console tests with JUnit 5. The launcher is exercised separately through Gradle.

These are build/configuration changes, not new game behavior. Existing unit
tests remain the regression suite. Future behavior changes must follow the
course's BVA, draft PR, red/green commits, and teammate-review workflow.

## Post-review verification

On December 14, 2026, the clean build passed all 303 tests with zero skips, failures or errors. JaCoCo covered 796/796 lines, 325/325 branches and 365/365 complexity units. PIT killed all 493 generated mutants with zero timeouts. Checkstyle and SpotBugs reported zero findings in production and test code.

The refactor split turn order, the draw pile, card transfers, Nope validation and console prompts into [separate classes](design/README.md#gameplay). The new tests cover a [stacked Attack on the last owed turn](bva/Attack.md#last-owed-turn), a [retry after four responses](bva/Nope.md#repeated-donor-responses), and a [blocked Favor target query](bva/Favor.md#listing-targets-during-reinsertion). The setup test now checks that the last name prompt ends the transcript if input stops there.

Two games launched through `./gradlew run` reached a winner, one in English and one in Spanish. Both runs restored the public screen after viewing a hand and after every kitten reinsertion.

## Shared-terminal and card-rule checks

The 2023 Grab & Game edition limits See the Future to two cards. The card tests cover piles of zero through four cards and check the following draws. The CLI tests use an echoed keyboard to check the handoff after hand inspection and Defuse reinsertion, including invalid input, EOF and a disconnected reader.

Against the prior production code, 14 of 300 JUnit cases failed on the preview or terminal behavior. On December 7, 2026, the [updated game](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commit/e34eb3e) passed all 300 tests with zero skips when we ran `./gradlew clean build qualityCheck --continue --console=plain`. JaCoCo covered all 753 lines, 333 branches and 321 complexity units. PIT recorded 446 of 446 mutations as killed, including the input loops that keep reading after EOF. Checkstyle and SpotBugs reported zero findings in production and test code.

## Final BVA review (December 5, 2026)

The [class and feature index](bva/index.md) links the boundary analyses. Checking the cases against their assertions revealed two gaps. [Attack with two copies](bva/Attack.md) now checks that one copy remains after play. [Shuffle with one card](bva/FutureAndShuffle.md) draws that card after shuffling and checks its identity.

On [PR #45](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/45), `./gradlew clean build qualityCheck --continue` passed with JDK 11. All 293 JUnit cases passed, with zero skips, failures or errors. Checkstyle and SpotBugs reported zero findings in main and test code. JaCoCo covered all 743 lines, 338 branches and 318 complexity units. PIT killed all 438 generated mutants.

## Verified baseline (November 16, 2026)

The [course schedule](https://docs.google.com/spreadsheets/d/1HjAOnpIdBHnfmZMq-UstxdC9lRjytlqslZ95WiOKJuQ/edit#gid=0&range=C15:C16) lists code coverage and mutation testing on November 4. On November 16, [PR #13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/13) added JaCoCo and PIT to project CI.

The full clean build and qualityCheck passed from IntelliJ: 40 tests, zero Checkstyle or SpotBugs findings, 100% JaCoCo line and branch coverage, and 38/40 PIT mutants killed (95%). The two surviving mutants remove Collections.shuffle calls in CardDistribution; the tests verify distribution constraints but do not establish randomness. No mutants are excluded to hide this gap.

SpotBugs initially reported CT_CONSTRUCTOR_THROW in the four setup classes. Making these concrete classes final resolves the finalizer-subclass risk while preserving constructor validation and all existing tests. They are no longer subclassable. No new gameplay behavior is introduced.

## Earlier local setup baseline

The [November 16 weekly report](weekly-report/report.md#progress-as-of-november-16) records a separate run on the combined setup branch. All 98 tests and both linters passed. JaCoCo covered 131/131 lines and 46/46 branches. PIT killed 62/65 mutants. These numbers describe that earlier build.

## Local turn and console results (November 24, 2026)

`./gradlew clean build qualityCheck --continue --console=plain` passed all 125 tests. Checkstyle and SpotBugs each reported zero findings in main and test code. JaCoCo covered 270/274 lines, 117/118 branches, and 121/123 units of cyclomatic complexity. The two missed complexity units are in `Main.main` and `WinCondition.getWinner`.

`ConsoleGame` covered 64/64 lines, 34/34 branches, and 25/25 complexity units. Its tests killed all 39 console mutants. Across the project PIT recorded 145 kills, one timeout in `Game.advance`, and two surviving shuffle removals in `CardDistribution`. The tests do not yet distinguish a shuffled deal from one that preserves the input order.

## Favor verification (November 25, 2026)

`./gradlew clean build qualityCheck --continue --console=plain` passed all 146 tests. Checkstyle and SpotBugs reported zero findings in both main and test code. JaCoCo covered 325/329 lines, 150/151 branches, and 145/147 complexity units across the project. The console covered 100/100 lines and 51/51 branches.

PIT killed all 43 mutations in the new Favor methods. Across the project it recorded 189 kills, one timeout in `Game.advance`, and two surviving shuffle removals in `CardDistribution`. A five-player game launched through Gradle also completed a Favor exchange and returned the turn to the player who asked.

## Gameplay regressions (December 4, 2026)

On merged main at `e2249ec`, 274 tests passed. PIT killed 413 of 433 mutations. Sixteen survived and four were uncovered. On `79dacfc`, the clean build and quality checks passed 292 tests with zero skips. Checkstyle and SpotBugs reported zero findings. PIT killed all 433 mutations, including removal of the Attack check during Defuse reinsertion. None timed out. [PR #43](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/43)

On `79dacfc`, JaCoCo covered 741/742 lines, 345/346 branches and 311/312 complexity units. The single missed path is the defensive default in `Game.PendingAction.execute`. The switch handles every value in `Game.Action`. Each public declaration supplies a valid action, and `declareAction(null)` is rejected before the switch. Adding a future enum constant without a handler would make the assertion reachable. The report includes this path in its denominator.

## Card effects and coverage

On `7351593`, the Java 11 clean build passed all 292 tests with zero skips. Checkstyle and SpotBugs reported zero findings in production and test code. JaCoCo covered 743/743 lines, 338/338 branches and 318/318 cyclomatic complexity units. PIT killed all 438 mutants. The coverage and mutation configuration stayed the same.

Each `Action` now requires an effect at construction. The game owns the Nope cancellation rule, and the console uses the same query before displaying private information. The dealing constructor separates pool preparation, dealing and final pile assembly while preserving the two shuffles.

## Setup shuffle regressions (December 1, 2026)

On the main code at `2791d82`, 232 tests passed and PIT reported that removing either setup shuffle survived. The [two seeded tests](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/blob/4007bc9/src/test/java/domain/CardDistributionTest.java) observe the leftover ordinary card and the order of the final two-card pile. Removing the pre-deal shuffle failed only `shufflesOrdinaryCardsBeforeDealing`. Removing the final shuffle failed only `shufflesTheAssembledDrawPile`. Restoring both calls passed both tests.

The clean run on `4007bc9` passed all 234 tests with zero skips and zero Checkstyle or SpotBugs findings. PIT killed all 24 mutations in `CardDistribution`. JaCoCo covered all 16 complexity units in that class. Across the project, PIT recorded 302 kills, four survivors, one timeout, and zero uncovered mutations. The survivors remove action checks in `Game.attack`, `availableCatPairs`, `catPair`, and `catPairTargets`. The timeout occurred in `Game.advance`. JaCoCo still shows two missed complexity units in `Game` and one in `WinCondition`. [Issue #33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33) tracks these remaining findings.
