---
id: H-2027-01-02-release-tag
title: CI creates the version tag
adrs: []
skills: [r-plan, r-develop, r-shell, r-github-pipeline, r-review, r-release]
roadmap: [W-2027-01-02-fry]
proposals: []
---

# CI creates the version tag

## Plan

The Makefile sets `TAG_VERSION_FILE = apm.yml`, so the CI job `release-tag` creates the tag after a merge that raises the version. Out of scope: a new version, the publish of an image, and the existing tag `v3.0.0`.

- size: small, because the change adds 3 lines to one file and 2 sentences to one document. The workflow does not change.
- Question: should CI create the version tags from now on? The owner chose "Yes, let CI create the tags" on 2027-01-02.

## Develop

The Makefile sets the variable, and `docs/pipeline-rules.md` says who creates the tag. r-shell was the language skill for the Makefile. The change has no line that a test can cover, and the target `release-tag` belongs to the skill collection, which tests it. `r-review` runs the gates.

- Decided: nothing without the owner.

## Review

- security: the job `release-tag` has `contents: write` and runs only on a push to the default branch. No secret is in the diff.
- privacy: no personal data in the diff.
- ux-ui: not applicable, no screen, control, or visual changes.
- api-design: not applicable, no route and no export changes.
- observability: `make release-tag` prints one line that says what it did. This change adds no message.
- performance: not applicable, no data path changes and no gain is claimed.
- [ADR-0007](../adr/ADR-0007.md): the change breaks no rule of it.

Gates: `make gates` passed with `TOOLS=host`: editorconfig, format, lint, test, and coverage. `make integration` did not run, because it starts containers. CI runs it. The log counts at least 1 skipped test, `OfficeProcessTest.shouldStartOfficeProcess`, which has `@Ignore` on master too and proves no id of this change.

Findings: `r-reviewer` found two low defects in the text, and both are fixed. The text did not name `ExtensionArchiveTest`, which expects the version too, and it did not say that `publish-container` does not wait for the tag. Left alone: no gate compares the files that repeat the version.

- plan: proven: CI runs the job after this change, `make ci-scope` prints `release-tag=true`.
- plan: proven: a raised version creates the tag, `make release-tag` in a clone with 3.0.1 in `apm.yml` pushed `v3.0.1` to a local test remote.
- plan: proven: the existing tag stays, `make release-tag` with 3.0.0 prints that `v3.0.0` exists and tags nothing.
- regression: none, this change fixes no fault.
