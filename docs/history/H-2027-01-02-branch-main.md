---
id: H-2027-01-02-branch-main
title: The documents name the branch main
adrs: []
skills: [r-plan, r-develop, r-review, r-release]
roadmap: [W-2027-01-02-73c]
proposals: []
---

# The documents name the branch main

## Plan

`CLAUDE.md`, the glossary, and the pipeline rules name the default branch `main`, because the default branch on GitHub is `main` since 2027-01-02. Out of scope: the word master with another meaning, which is the Keycloak realm in `odictl` and the field masters of LibreOffice, and the repeated version numbers.

- size: small, because the change edits one line of `CLAUDE.md` and two lines under `docs/`.
- Question: should the branch name change in `CLAUDE.md` and the two documents? The owner chose "Yes, edit the three lines" on 2027-01-02.

## Develop

Three lines name `main`. The files are documents, so no language skill applies and no line can be covered by a test. The makefiles and the workflow read the default branch from Git and GitHub, so they need no change. `r-review` runs the gates.

- Decided: nothing without the owner.

## Review

Not invoked yet.
