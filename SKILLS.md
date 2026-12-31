# Agent skills registry

Skills live in `.claude/skills/`. Third-party ones are unmodified copies pinned to a commit, with their licence alongside. `CLAUDE.md` decides when each is used and where Forme's rules override them.

## Workflow
The primary workflow is `CLAUDE.md` plus four Superpowers skills. The full Superpowers plugin is not installed because its start-up hook asks for skills at "even a 1% chance", which conflicts with using the fewest skills. pstack's `poteto-mode` is not installed because it is a second orchestrator, relies on subagents and a Cursor plugin, and prefers proceeding over asking.

## Installed: third-party
| Skill | Use it for | Source path | Scripts, access and conflicts |
|---|---|---|---|
| `writing-plans` | Features spanning several steps | [obra/superpowers][sp] `skills/writing-plans` | Refers to skills not installed here |
| `test-driven-development` | Behaviour changes | [obra/superpowers][sp] `skills/test-driven-development` | None |
| `systematic-debugging` | Bugs and failing tests | [obra/superpowers][sp] `skills/systematic-debugging` | `find-polluter.sh` calls `npm test`, so it is no use here |
| `verification-before-completion` | Before claiming success | [obra/superpowers][sp] `skills/verification-before-completion` | None |
| `sharpen` | Deepening a prompt. **Manual:** `/sharpen` | [cursor/plugins][ps] `pstack/skills/sharpen` | None |
| `reframe` | Finding expert terms. **Manual:** `/reframe` | [cursor/plugins][ps] `pstack/skills/reframe` | Checks links, so needs web access |
| `android-cli` | SDK, emulator, installs, screenshots | [android/skills][an] `devtools/android-cli` | The tool's installer runs a script from `dl.google.com`; ask first |
| `testing-setup` | First test setup | [android/skills][an] `testing/testing-setup` | Defaults to installing Hilt; overridden |
| `navigation-3` | Navigation structure | [android/skills][an] `navigation/navigation-3` | None |

| Source | Version | Commit | Commit date | Licence |
|---|---|---|---|---|
| obra/superpowers | 7.1.0 | `522986dabe61efd8bee711a6ffe30df679cf6195` | 2026-12-11 | MIT |
| cursor/plugins (pstack) | 0.15.51 | `6806285baa693aa11896f68bdb1b9d12d54ff779` | 2026-12-31 | MIT |
| android/skills | no version stated | `c3391a1fd07434c7d4e4b34838cbca26e5f569d0` | 2026-12-24 | Apache 2.0 |

## Installed: written for Forme
| Skill | Use it for | Gap it fills |
|---|---|---|
| `forme-training-rules` | Phases, pause, dates, sessions, totals | Rules specific to this app |
| `forme-room-safety` | Database, migrations, seed data, export and import | No official Room skill found |
| `forme-exercise-media` | Animations, form accuracy, rights, owner approval | Nothing suitable found |
| `forme-ui-accessibility` | Every screen and component | No official Compose accessibility skill found |

Architecture decisions and the release checklist are in `docs/PLAN.md`. They did not need skills.

## Add later, only if needed
| Skill | Source | When |
|---|---|---|
| `jetpack-compose-performance` | android/skills | A slowdown has been measured |
| `r8-analyzer` | android/skills | Preparing the release. Runs Python and needs `protobuf` |
| `property-based-testing` | trailofbits/skills | Date rules need wider coverage. May need a new test library |
| `differential-review` | trailofbits/skills | A risky change needs more than `/security-review` |

Trail of Bits skills are licensed CC BY-SA 4.0.

## Reviewed and not used
| Item | Reason |
|---|---|
| GitHub Spec Kit | A second full workflow; the spec already exists |
| Superpowers `brainstorming` | Asks one question at a time; this project asks up to five together |
| Trail of Bits `supply-chain-risk-auditor` | Covers npm, PyPI and Go, not Gradle |
| Anthropic `frontend-design` | Aimed mainly at web design |
| Community Android skill packs | The Room and accessibility skills read were short, generic checklists |

## Verification on 31 December 2026
Fresh Claude Code 2.1.358 sessions were started in this repository.

- **Discovery:** all 13 skills were found, and `/sharpen` and `/reframe` appeared as commands.
- **Selection:** these were dry runs, with editing and command tools turned off.

| Request | Skills chosen |
|---|---|
| Fix a typo in the README heading | none |
| Which phase to show after resuming five days late | `forme-training-rules`, `test-driven-development` |
| Add a notes column to `WorkoutSession` | `forme-room-safety`, `test-driven-development` |
| Build the monthly progress calendar | `forme-ui-accessibility`, `forme-training-rules`, `test-driven-development` |
| A partial workout loses its ticks after restart | `systematic-debugging`, `forme-room-safety`, `test-driven-development` |
| Add the leg press animation | `forme-exercise-media`; refused to add it without owner approval |
| Make the app better for the gym | none; asked two questions |
| `/sharpen` with a prompt | refined the prompt and wrote no tests |

**Not tested:** `/reframe` was found but not run. `writing-plans`, `navigation-3`, `testing-setup`, `android-cli` and `verification-before-completion` were found but not exercised. Selection is a model's judgement, so results can vary.

## Updating a skill
1. Read the upstream changes since the pinned commit, including scripts.
2. Replace the whole folder, keeping the licence file.
3. Update the commit here, and recheck the overrides in `CLAUDE.md`.
4. Repeat a few of the requests above in a fresh session.

[sp]: https://github.com/obra/superpowers
[ps]: https://github.com/cursor/plugins
[an]: https://github.com/android/skills
