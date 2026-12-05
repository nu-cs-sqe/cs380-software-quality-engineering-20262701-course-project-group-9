# Course checklist

| Item | Where we are | Next step |
| --- | --- | --- |
| Instructor meeting | Completed October 27; [notes](project-management/discussion-record.md) added from the transcript | Follow up on the agreed workflow |
| Weekly planning and progress | [Weekly report](weekly-report/report.md); Saturday meetings confirmed | Weeks 3 and 7 cite Discord and commits. Confirm any further decisions with both teammates |
| Reference project and interface | English and Spanish CLI supports setup and turns | Review the bilingual controls and card prompts in PR #38 |
| Setup requirements | [Story, acceptance criteria, and use case](requirements/game-setup.md) written | [Issue #30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/30) records the Canvas setup decision. [PR #42](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/42) implements the 2–4 player deal |
| Design | [Classes and responsibilities](design/README.md) documented | Agree on gameplay and interface methods |
| BVA and TDD | [BVA index](bva/index.md); separate failing-test and implementation commits for setup, turns, and the console | Keep using test-first development; #8's original sequence is based on Austin's explanation |
| Checkstyle and SpotBugs | Configured and passing | Keep new code passing |
| JaCoCo and PIT | [All 438 mutations killed and all 318 complexity units covered](quality-tools.md#card-effects-and-coverage) on `7351593` | [Issue #33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/33) tracks review of the verified gameplay changes |
| Integration tests | Eight cases passed across setup, Defuse and elimination | Austin to review the [integration evidence](testing/integration-plan.md#canvas-24-player-verification) in #29 |
| Internationalization | Choose English or Spanish at startup. A third locale was registered and selected using two resource files. See the [translation guide](design/i18n-plan.md) | Isaiah implemented #28. Austin to review the Spanish wording and gameplay in PR #38 |
| Finished product | CLI plays through last-survivor and two-steal wins in English and Spanish | [Cat Pair victory](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/41) and [Canvas setup](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/pull/42) merged |

The language and two-feature integration requirements above come from page 3 of the project grading rubric under A: Excellent. Week 7 also asks us to discuss both plans and document them on the project board. The board tracks [integration testing](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29) and [English/Spanish](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/28). Issue #28 tracks the language implementation and review.
