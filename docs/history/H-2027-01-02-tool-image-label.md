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

- security: no secret, listener, or input changes. One build argument goes.
- privacy: no personal data in the diff.
- ux-ui: not applicable, no screen, control, or visual changes.
- api-design: not applicable, no route and no export changes.
- observability: not applicable, no message and no log line changes.
- performance: no gain is claimed. The checksum changes once, so CI and each laptop build the tool image once more.
- [ADR-0007](../adr/ADR-0007.md): the change breaks no rule of it.

Gates: `make gates` passed with `TOOLS=host`: editorconfig, format, lint, test, and coverage. `make integration` did not run, because it starts containers. CI runs it. The log counts at least 1 skipped test, `OfficeProcessTest.shouldStartOfficeProcess`, which has `@Ignore` on master too and proves no id of this change.

Findings: none. Left alone: the label of the service image, which has another purpose.

- plan: proven: the checksum depends on the name of the tool image without the label, `make tool-image-sum` prints 3456834334, and another number with `NAME=odisee26`.
- plan: proven: `JDK_IMAGE` still reaches the build, the expanded `TOOL_IMAGE_BUILD_ARGS` holds it.
- regression: none, this change fixes no fault.
