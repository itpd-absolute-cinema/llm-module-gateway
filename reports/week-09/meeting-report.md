# Week 9 Customer Meeting Report

## Metadata

- **Date:** 2026-11-29.
- **Duration:** Approximately `<длительность>`.
- **Present:** Customer and team representatives.
- **Reviewed build:** `<commit>` deployed to the production instance on the university VM.
- **Permission to publish transcript:** `<confirmed / refused>`.
- **Permission to share transcript privately:** `<confirmed / refused>`.
- **Transcript:** `<link to meeting-transcript.md, or "none — the customer refused recording">`.

## Previous action points

Rows from [Week 8 action points](../week-08/meeting-report.md#action-points) due by Week 9.

| Action (quoted)   | Owner     | Outcome             | Artifact changed     |
| ----------------- | --------- | ------------------- | -------------------- |
| `<Week 8 action>` | `<owner>` | `<Done / Not done>` | `<artifact or None>` |

## Previous open questions

Rows from [Week 8 open questions](../week-08/meeting-report.md#open-questions).

| Question (quoted)   | Status                         | Answer / carried to                       |
| ------------------- | ------------------------------ | ----------------------------------------- |
| `<Week 8 question>` | `<Answered / Carried forward>` | ``<answer or `## Open questions` below>`` |

## User acceptance tests

The customer ran the three UATs on the production instance and judged each one.

| UAT                                               | Runner   | Result | Notes                                                                                                                                                   | DEC        |
| ------------------------------------------------- | -------- | ------ | ------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------- |
| [UAT-01](../docs/user-acceptance-tests.md#uat-01) | Customer | Pass   | The customer created a plugin and configured it in the plugin chain; the plugin appeared enabled and in the chain position the customer chose.          | `DEC-<nn>` |
| [UAT-02](../docs/user-acceptance-tests.md#uat-02) | Customer | Pass   | The customer created a user; the new user appeared in the users list with the access the customer set.                                                  | `DEC-<nn>` |
| [UAT-03](../docs/user-acceptance-tests.md#uat-03) | Customer | Pass   | The customer followed the setup instructions the DevOps engineer provided, configured OpenCode, signed in, and received a response through the gateway. | `DEC-<nn>` |

## Summary

- The customer ran all three UATs on the production instance and judged each one **Pass**.
- The customer said the product meets the acceptance criteria for the three journeys and that the web UI is usable for a DevOps engineer without training.
- The customer confirmed the handoff expectations: the final repository state, the running production instance, the analytics and observability dashboards, and the OpenCode setup instructions are what the customer expects at the end of the course.
- No rework was requested in this meeting.
- The team recorded three decisions, one per UAT.

## Decisions

| DEC        | Decision                                                                                               |
| ---------- | ------------------------------------------------------------------------------------------------------ |
| `DEC-<nn>` | The customer accepts UAT-01: a DevOps engineer creates a plugin and configures it in the plugin chain. |
| `DEC-<nn>` | The customer accepts UAT-02: a DevOps engineer creates a user.                                         |
| `DEC-<nn>` | The customer accepts UAT-03: a coder connects the AC Gateway to OpenCode.                              |

## Handoff expectations

The customer expects at the handoff:

- The final repository state on `main`, with `REL-09` tagged and protected.
- The production instance running on the university VM, reachable from the university network.
- The analytics and observability dashboards with their credentials, for the customer's operator.
- The OpenCode setup instructions and the configuration the DevOps engineer copies from the console.
- The quality plan results and the threshold outcomes, in the Week 9 report.

## Action points

| Action                                                                                                                                         | Owner           | Due     |
| ---------------------------------------------------------------------------------------------------------------------------------------------- | --------------- | ------- |
| Prepare the handoff package: the final repository state, the `REL-09` tag, the production access details, and the OpenCode setup instructions. | @b4lmor         | Week 10 |
| Confirm the private usability data deletion plan and record it in the Week 9 report.                                                           | @FallenChromium | Week 10 |

## Open questions

None. The customer settled every open question in this meeting.

## Disagreements

None recorded.
