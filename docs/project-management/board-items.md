# Group 9 project board

[Open the live board](https://github.com/orgs/nu-cs-sqe/projects/134). Isaiah maintains it for Group 9. Isaiah Hashimoto and Hanwen (Austin) Liu are the active team members. GitHub adds new repository issues to the board automatically. Use the board for current status and the issue for acceptance criteria, design notes, and the linked PR.

| Work | Issue | Agreed responsibility |
| --- | --- | --- |
| Soundcheck | [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/24) | Isaiah implemented the card. Austin was asked to review [PR #25](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/25). |
| Austin’s original card | [#26](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/26) | Austin volunteered. Name, effect, and boundaries are his first design decisions. |
| Additional win condition | [#27](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/27) | Austin agreed on December 2 to the two-steal Cat Pair rule. Isaiah implemented it in [PR #41](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/41) for Austin to review. |
| English and Spanish | [#28](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/28) | Isaiah implemented startup language selection. Austin to review the wording and gameplay in [PR #38](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/38). See the [translation guide](../design/i18n-plan.md). |
| Integration testing | [#29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29) | Isaiah verified eight cases across both features. Austin reviews the [mapped tests and CI](../testing/integration-plan.md#canvas-24-player-verification). |
| Game setup and Canvas rules | [#30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/30) | Isaiah selected the Canvas 2–4 player setup. Austin reviews the implementation in [PR #42](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/42). |
| Quality findings on main | [#33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33) | Isaiah added the regression tests in [PR #43](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/43). Austin reviews the [results and defensive coverage exception](../quality-tools.md#gameplay-regressions-december-4-2026). |
| Two-person scope and card credit | [#34](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/34) | Isaiah coordinates the board update. Both teammates should confirm card credit and record any course staff guidance. |
| Board and weekly report | [#31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/31) | Isaiah is updating the board links and the [weekly report](../weekly-report/report.md). |

## How we use the board

1. Write or pick an issue with an owner and acceptance criteria. Move it to Ready when the scope is agreed, then to In progress when work starts.
2. For new behavior, document the boundaries, open a linked draft PR after the first commit, and run the failing tests before implementing the change.
3. When the change passes its checks, move it to In review and request the other teammate’s review. Move it to Done when the accepted change reaches main.
4. Link issues and PRs in the weekly report. Record what we planned, what landed, and what is still open.

The [discussion record](discussion-record.md) preserves earlier assignments and the October 27 instructor meeting. The live board was established in Week 9.
