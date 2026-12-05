# Weekly report

We meet on Saturdays unless we have already met on another day that week. See the [meeting notes](../project-management/discussion-record.md) for the instructor's feedback and our recorded decisions. Earlier entries have been updated with the latest PR outcomes.

## Week 3 (10/12–10/18)

On October 18 we used [team Discord](https://discord.com/channels/1560122354753871912/1560122355588669505) to get everyone into the GitHub group. Austin requested access, Isaiah offered to add teammates by username, and Gabriel asked to be added. We also flagged that the Discord group number differed from the repo name. The [starter commit](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commit/21ae445) added the Gradle project and reporting template that day. The template contains example tasks. We have no dated record of a Week 3 game choice or requirements-review meeting.

## Week 4 (10/19–10/25)

- We chose Exploding Kittens after Austin suggested using the available reference project.
- Isaiah updated the repository configuration, README, contributors, build badge, and Java 11 CI in PR #1.
- Austin volunteered to update the weekly report.
- We booked the instructor meeting for October 27 at 4:30 p.m.
- Setup design was documented later in [game-setup.md](../design/game-setup.md).

## Week 5 (10/26–11/01)

- Austin implemented player count validation for 2–5 players, documented BVA, and added eight passing JUnit tests using TDD. [PR #2](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/2) is merged.
- We completed the instructor meeting on October 27. Isaiah attended from the start, and Austin joined late. We discussed the project board, shared design, draft PRs, interface choice, and weekly reports. See the [notes](../project-management/discussion-record.md).

## Week 6 (11/02–11/08)

- Austin completed Player Name Management, including default names, validation, BVA, and tests. PR #5 is merged.
- Austin split the PlayerNames constructor into smaller methods after the instructor's feedback. All 15 existing tests passed. PR #7 is approved and merged.
- Austin added Player and PlayerInitializer with IDs, names, alive status, and empty hands in PR #8, now approved and merged. He explained that he ran tests before implementing the classes but committed both together, so the original red/green steps are not separate commits.
- In Discord, Austin took player initialization, Isaiah took deck setup, and Gabriel took card distribution. Gabriel later clarified that distribution takes a supplied list of cards; building the standard deck was separate work.

## Week 7 (11/09–11/15)

- On November 10 Gabriel’s [card distribution PR #9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/9) merged. In [team Discord](https://discord.com/channels/1560122354753871912/1560122355588669505), Austin requested review on three PRs that day and followed up on November 15 because pending review was blocking the next step.
- The November 12 instructor feedback called for a smaller card distribution constructor and the game name in the README ([initial feedback](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commit/573f1f2), [follow-up](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commit/654bf3c)). On November 15 [deck validation and its BVA/tests](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commit/822cbd5) were committed. [PR #12](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/12) merged the following week.
- These messages and commits establish the review bottleneck and the work completed. We have no dated record of a separate Week 7 planning meeting or additional assignments.

## Week 8 (11/16–11/22)

### Plan

Finish connecting setup, add the standard deck, and run the required quality tools. Next, agree on the interface and divide up turn logic, card effects, elimination, and winning.

### Progress as of November 16

| Work | Status |
| --- | --- |
| Isaiah: Checkstyle, SpotBugs, JaCoCo, and PIT (#13) | Approved, merged, and on main |
| Isaiah: turn initialization (#14) | On main through #15 |
| Isaiah: setup integration and tests (#15) | Approved, merged, and on main |
| Isaiah: 56-card deck and smaller distribution methods (#16) | Approved and merged into feature/game-setup-integration after #15; still needs to reach main |
| Remove Evan from the current team list (#17) | Merged into main |
| Combine remaining #16 work with main and update docs | On local chore/complete-setup-report; not pushed |

The combined local branch passed all 98 tests and both linters. JaCoCo reported 100% line and branch coverage; PIT killed 62 of 65 mutants. The full clean build and qualityCheck passed. See [quality tools](../quality-tools.md) for the remaining mutants.

### Next steps

- Review the [integration plan](../testing/integration-plan.md) and [i18n plan](../design/i18n-plan.md) together and assign owners.
- Choose GUI or CLI and agree on the gameplay classes/methods before splitting work.
- Choose a second language if aiming for an A. The rubric requires two languages at game start; Spanish is only a suggestion.
- Decide how to handle extra Defuse cards for 2–3 players.
- Post the [draft tasks](../project-management/board-items.md) to the project board with owners and linked PRs.
- Create a PR for the local setup and documentation work when ready to push.

The setup requirements, design, BVA notes, meeting notes, and course checklist are written. The game still needs an interface and playable turns through a win condition.

## Week 9 (11/23–11/29)

### Board, reviews and rules check, November 26

Isaiah set up the [Group 9 board](https://github.com/orgs/nu-cs-sqe/projects/134) and linked it to the repo. The playable CLI, Favor, and Austin’s See the Future/Shuffle changes merged in [#21](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/21), [#22](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/22), and [#23](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/23). Austin addressed review feedback about clearing the private preview and checking Shuffle’s actual draw order. Soundcheck is tracked in [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/24) with [PR #25](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/25) awaiting Austin’s review. Its issue and draft PR were opened after implementation. For the board and report update, [#31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/31) was opened before editing and [draft PR #32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/32) after the first commit.

Austin volunteered for [an original card](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/26). We still need to agree on credit for Skip, which was already on main, and agree on owners for the [additional win condition](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/27), [English/Spanish implementation and translation review](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/28), and [remaining integration work](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29). Isaiah is tracking the two-person scope and card credit in [#34](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/34). [#33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33) records the remaining mutation and coverage findings. Eight focused integration cases passed across game setup, Defuse, and the winner announcement. The [setup comparison](../requirements/game-rules.md) identifies an edition mismatch to resolve in [#30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/30).

### Planning update, November 24

Isaiah reported the command-line interface, English/Spanish, and following the Canvas-linked rules. He will manage the board. Gameplay and test assignments still need owners. Verify the exact Canvas rule source before changing the dealing rules.

After Isaiah fetched the repository, we integrated origin/main at 0907c12 locally. This includes Austin's player elimination (#18), winner detection (#19), and Week 8 report (#20). Those PRs are merged. Their implementation commits did not include the reported elimination BVA or new tests; follow-up coverage is being added locally. PR #16 is still only on the feature branch and our local branch, not remote main.

The older report from #20 was reconciled into this file. Its claim that #16 reached main and its pending-review labels for #18 and #19 were corrected. The November 16 quality results above are historical, not results for the newly integrated code.

### Local turn and CLI verification, November 24

The turn engine passed its eight test-first cases and was committed on `feature/playable-turns` (`4bdf17a`). On `feature/command-line-game`, eight console tests first failed against a stub (`9c07d6c`) and passed after setup and turns were connected (`caf463f`). The game now runs in a terminal with 2–5 players. It accepts hand, draw and Skip commands, handles Defuse reinsertion, and announces the last survivor.

After mutation testing we added regression checks for the prompts, Skip, and invalid starting players. All 125 tests and both linters passed. A full game using the Gradle launcher ended with a winner. The [quality report](../quality-tools.md) lists the surviving mutants and coverage gaps. Both feature branches are local and await team review. Remaining work includes the other card effects, invented cards, a second win condition, and language selection.

### Team update, November 25

Isaiah Hashimoto and Hanwen (Austin) Liu are the two active members of Group 9.

### Favor, November 25

PR #21 merged the playable CLI into `main`. On `feature/favor-card`, the [Favor boundary analysis](../bva/Favor.md) preceded 20 failing tests for the card and shared-keyboard interface. A later regression test reproduced premature handoff before the fix. The [clean quality run](../quality-tools.md) passed all 146 tests, and a five-player game exercised Favor through the normal launcher. Teammate review is pending.

### Soundcheck, November 25

PRs #22 and #23 merged Favor, See the Future, and Shuffle. The Soundcheck feature branch adds an original card with a public count of kittens near the top of the pile. The [boundary analysis](../bva/Soundcheck.md) came first (`d7bd436`), followed by 15 failing cases (`ed4cd61`) and the implementation (`9e5e975`). All 171 tests passed in the clean quality run. Checkstyle and SpotBugs reported zero findings. A five-player game exercised the new card through the Gradle launcher.

## Week 10 (11/30–12/6)

### Final review, December 5

Course staff approved the [two-person team](../../README.md#team-scope-and-card-contributions). Austin approved and merged [PR #43](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/43). [Build #106](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/actions/runs/47556584805) passed on the [merge commit](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commit/e5fb9d37b63ecfdff01780818652e382a96bca0e). The [quality report](../quality-tools.md#card-effects-and-coverage) records 292 passing tests, 438 of 438 mutants killed, and full coverage of 318 complexity units, 338 branches and 743 lines. Checkstyle and SpotBugs reported zero findings.

Austin reviewed both [integration scenarios](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29): setup through the first turn for 2–4 players, and drawing a kitten through Defuse and reinsertion or elimination. The [integration plan](../testing/integration-plan.md#canvas-24-player-verification) identifies the automated cases. A separate manual game exercised Nope, Defuse and elimination and ended with “Alice wins!” and a successful Gradle run. [Integration review #29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29) and [quality follow-up #33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33) are closed.

The [BVA index](../bva/index.md) now covers every domain class and both public nested action types. In [PR #45](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/45), Isaiah added an Attack regression and strengthened the single-card Shuffle assertion. The [clean quality run](../quality-tools.md#final-bva-review-december-5-2026) passed all 293 tests.

The [CI workflow history](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/commits/main/.github/workflows/build.yml) records the October 21 setup. The [main branch protection rule](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/settings/branch_protection_rules/85178751) requires one approving review, an up-to-date branch and a passing build. The rule applies to administrators as well. One teammate will submit the repository URL to [Canvas](https://canvas.northwestern.edu/courses/258102/assignments/1809934) by Monday, December 7 at 11:59 p.m. Central.

### Gameplay regression checks, December 4

PRs #41 and #42 merged. Isaiah opened [PR #43](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/43) for [issue #33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33). The merged baseline had 274 passing tests and 20 undetected mutations. The new tests exercise the Attack restriction, stale declarations, private handoffs and the Spanish launcher. On `79dacfc`, 292 tests passed and PIT killed all 433 mutations. The [quality report](../quality-tools.md#gameplay-regressions-december-4-2026) records the one path missed on that revision. The [follow-up on `7351593`](../quality-tools.md#card-effects-and-coverage) covers all 318 complexity units and kills all 438 mutants. It also addresses the instructor’s dealing-constructor feedback and centralizes the Nope rule. The [two integration scenarios](../testing/integration-plan.md#canvas-24-player-verification) are ready for Austin’s review in [#29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29).

### Canvas setup, December 4

Isaiah selected the 2–4 player Canvas deal for [issue #30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/30). [PR #42](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/42) uses the 42-card base plus four Favors, Soundcheck and Second Chance. Spare Defuses enter the pre-deal shuffle. Players start with six cards and the draw pile holds 34, 29 or 24 cards.

The [boundary cases](../bva/CanvasSetup.md) came first in `06c1307`. The previous setup failed 28 tests in `f43e024`. The implementation in `5c50b6d` passed all 263 branch tests. Checkstyle and SpotBugs reported zero findings. PIT killed all 29 mutations across PlayerSetup, StandardDeck, CardDistribution and GameSetup, and JaCoCo covered every line and branch in those classes. Both launch languages rejected one and five players and started a six-card game at the last seat for each valid count. Austin’s review is pending.

### English and Spanish, November 30

After Cat Pair merged in [PR #37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/37), Isaiah opened [PR #38](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/38) for [issue #28](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/28). The [boundary analysis](../bva/LanguageSelection.md) came first (`e4d0adb`). Ten cases compiled and failed on the English-only game (`7fe1d1d`) before the implementation (`3bf1eb2`). The console now uses the selected language through setup, card actions, private reveals, and the winner announcement.

All 232 JUnit cases passed. Checkstyle and SpotBugs reported zero findings. PIT recorded 300 killed, six surviving, one timed out, and zero uncovered mutations. Both languages ran through the normal launcher. A temporary third language appeared in the menu and reached its translated setup prompt after changing only resource files. Austin’s review of the Spanish wording and gameplay is pending.

### Setup shuffle tests, December 1

After the English/Spanish PR merged, [PR #39](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/39) addressed the two setup shuffle findings in [#33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33). Removing either shuffle now fails its corresponding test. The clean run passed 234 tests, and PIT killed all 24 mutations in CardDistribution. The [quality report](../quality-tools.md) records the remaining gameplay findings.

### Cat Pair victory, December 4

Austin agreed on December 2 that two successful Cat Pair steals by the same player win the game. Isaiah built [PR #41](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/41) on the merged [Nope response flow](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/40). The [boundary analysis](../bva/CatPairWin.md) came first in `bd8f75c`. Six of nine new cases failed on the prior game in `bdf92db`. The implementation in `872d862` made them pass. Follow-up tests cover starting a fresh game with the same players, rejecting further moves and leaving the next console command unread.

The clean build and quality checks passed all 276 JUnit cases. Checkstyle and SpotBugs reported zero findings. JaCoCo covered all 19 lines, 12 branches and 11 complexity units in WinCondition. PIT killed all 10 mutations in that class. Across the project, 419 mutations were killed, 16 survived and four lacked coverage. [Issue #33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33) tracks the remaining quality work.

In separate English and Spanish runs of the normal launcher, Ana stole two cards from Bo using Cattermelon and Rainbow-Ralphing Cat pairs from ordinary shuffled deals. Both games announced her win before a draw. The automated bilingual transcript tests also verify that the private reveal is cleared before the announcement. Austin’s review of [issue #27](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/27) is next.
