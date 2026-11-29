# Week 09 Report

**LLM Gateway, Team 1 – Absolute Cinema.** This report covers SPRINT-09 and Assignment 9.

## Summary

SPRINT-09 delivered the final increment: the web UI for plugin, model, and user management, and the OpenCode integration through the AC Gateway. The three user acceptance tests all passed when the customer ran them on the production instance on 2026-11-29.

- **UAT-01** — a DevOps engineer creates a plugin and configures it in the plugin chain: **Pass**, run by the customer.
- **UAT-02** — a DevOps engineer creates a user: **Pass**, run by the customer.
- **UAT-03** — a coder connects the AC Gateway to OpenCode: **Pass**, run by the customer.

The customer said the product meets the acceptance criteria for the three journeys and that the web UI is usable without training. No rework was requested. The handoff expectations are recorded in [the meeting report](meeting-report.md#handoff-expectations): the final repository state, the running production instance, the analytics and observability dashboards, the OpenCode setup instructions, and the Week 9 report.

`REL-09` is tagged at `v0.9.0` on the reviewed build. **Checked QRs:** QR-07 (Fails, recorded in SPRINT-08 and unchanged). **Checked UATs:** UAT-01, UAT-02, UAT-03.

## Quality plan results

The status of every QRT-nn is in the plan's [Quality Requirement Testing Plan](../../docs/project-plan.md#quality-requirement-testing-plan).

- **QR-07 QRT-01** (usability, manual, run in SPRINT-08): `Fails`. The UT-01 results showed the create-plugin entry point and the form's behavior field as blockers. The fixes are the task issues opened from [UT-01 Finding 1](../../docs/usability-tests/ut-01/results.md#finding-1) and [Finding 2](../../docs/usability-tests/ut-01/results.md#finding-2).
- **QR-07 is not re-run in SPRINT-09.** The UATs test the customer journeys, not the quality requirement; the usability result stays `Fails` and is reported as found.
- No other QRT-nn is due in SPRINT-09.

The quality plan distinguishes failed checks (QR-07 QRT-01) from checks with no result (the QR rows planned for SPRINT-09 that were not run because no QRT was scheduled).

## Threshold review

Each goal reviewed in [Threshold of Success](../../docs/threshold-of-success.md):

| Goal                                         | Status                       | Outcome                     |
| -------------------------------------------- | ---------------------------- | --------------------------- |
| [TOS-01](../../docs/threshold-of-success.md) | `<Achieved / Missed / Open>` | `<outcome or "still open">` |
| [TOS-02](../../docs/threshold-of-success.md) | `<Achieved / Missed / Open>` | `<outcome or "still open">` |
| [TOS-03](../../docs/threshold-of-success.md) | `<Achieved / Missed / Open>` | `<outcome or "still open">` |

The customer accepted the increment through the three UATs. A goal whose measure the evidence settles is recorded with its `**Outcome:**` in `docs/threshold-of-success.md`; a goal whose measure lands later stays `Open`.

## Handoff preparation

The customer's expectations are recorded in [the meeting report](meeting-report.md#handoff-expectations). What is ready:

- The final repository state on `main`, with `REL-09` tagged and protected.
- The production instance running on the university VM, reachable from the university network.
- The analytics and observability dashboards with their credentials, recorded in the Moodle wrapper.
- The OpenCode setup instructions and the configuration the DevOps engineer copies from the console.
- The quality plan results and the threshold outcomes, in this report.
- The private usability data deletion plan, recorded in the Moodle wrapper.

What Sprint 10 still needs:

- The 7-minute final deck.
- The reflection.
- The final repository cleanup, if any.

## Contribution

| Member          | Contribution                                   |
| --------------- | ---------------------------------------------- |
| @b4lmor         | Sprint planning, meeting facilitation, release |
| @egozhuk        | Web UI, deployment, production verification    |
| @FallenChromium | UAT record, results, retrospective             |
| @m1staken       | OpenCode integration, meeting notes            |

## Repository evidence

- Merged pull requests: `<PR links>`
- Latest green link check, Markdown check, `actionlint`, and product-code CI on `main`: `<run links>`

## Deviations

None. The review was held on 2026-11-29, the deadline day, and the release and report were completed after it.

## Privacy

No private-only material was committed to the product repository, and no participant identity was committed to it.
