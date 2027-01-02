---
id: H-2027-01-02-tool-image-label
title: Remove the label of the tool image
adrs: []
skills: [r-plan, r-develop, r-shell, r-review, r-release]
roadmap: [W-2027-01-02-9zc]
proposals: []
---

# Remove the label of the tool image

## Plan

The Makefile sets no `TOOL_IMAGE_BUILD_ARGS`, because `tool-image.mk` of Regelwerk v0.53.0 and later counts the name of the tool image in its checksum. Out of scope: every other setting of the tool image.

- size: small, because the change removes 4 lines of one file.

## Develop

The Makefile no longer sets `TOOL_IMAGE_BUILD_ARGS`, so the default of `tool-image.mk` applies, which still passes `JDK_IMAGE`. r-shell was the language skill for the Makefile. The change has no line that a test can cover, and the behaviour belongs to the skill collection, which tests it. `r-review` runs the gates.

- Decided: nothing without the owner.

## Review

Not invoked yet.
