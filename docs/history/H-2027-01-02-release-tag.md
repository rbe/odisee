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

Not invoked yet.
