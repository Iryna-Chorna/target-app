# Project Plan: target-app and AI-assisted test workspace

Assumes about one focused hour per day on hands-on work, plus one hour of listening.
Phases are approximate and may shift.

## Gates (must be met before the next step starts)

1. **v1.0-clean** is tagged only when `mvn test` passes locally and the app runs at http://localhost:8080.
2. **AWS deployment** starts only after v1.0-clean is tagged. The deployed app must pass the same API tests against the AWS URL.
3. **Bug versions** are introduced only after the clean app is deployed and the bug catalog exists.

## Phases

| Weeks | Focus | Output |
|-------|-------|--------|
| 1–3 | Claude 101, AI Fluency | Design note, prompt log |
| 3–5 | Claude Code 101, Claude Code in Action | v1.0-clean tagged, full test suite, CLAUDE.md |
| 4–6 | AWS deployment (with guidance, step by step) | Clean app running on AWS, deployment notes, IaC files |
| 5–7 | Agent skills | Two or three skills in .claude/skills/, each tested on a real task |
| 6–7 | Bug versions | BUG_CATALOG.md, tagged bug versions (v1.1-api-bugs, v1.2-ui-bugs) |
| 7–9 | Claude API | Triage tool returning structured JSON, evaluation against the bug catalog |
| 9–11 | MCP Advanced Topics | MCP server exposing test runner and bug catalog, used from Claude Code |
| 12 | Consolidation | Exam domain review, before-and-after triage evaluation |

Phases 3–7 overlap on purpose. Weeks 4–6 pair Claude Code learning with AWS work, so keep the coding hour and listening hour split across both.

## Bug catalog format

Each entry in BUG_CATALOG.md records:

- **ID**: for example, BUG-API-001
- **Layer**: unit, API, or E2E
- **Tag**: the version where the bug appears
- **Description**: what is wrong and the expected behavior
- **Detecting test**: the test expected to catch it

## Risks

- Keep the app small. Complexity belongs in the tooling and tests.
- Keep AWS costs in check with budget alerts and tear down unused resources.
- Keep API keys out of the repository.
