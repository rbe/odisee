---
id: H-2026-12-30-assistant-tools
title: Tools of Odisee for the assistant of OrgMe
adrs: [ADR-0001, ADR-0006, ADR-2026-12-30-znp]
skills: [r-develop, r-record, r-jvm, r-review, r-security, r-privacy, r-ux-ui-design, r-api-design, r-observability, r-performance]
roadmap: []
proposals: []
---

# Tools of Odisee for the assistant of OrgMe

## Plan

The owner chose on 2026-12-30 to finish the assistant tools of `rbe/finanzdesk`. `r-plan` was not invoked, because rule 17 of the contract fixes the design.

## Develop

`GET /tools` lists four tools. New routes list the templates, fill a Writer template with values, and answer the file of a job. jvm: the language skill for the changed files.

## Review

`make gates` passed. security: a tool sets only values, no macro. privacy: files only for their user. ux-ui-design: no screen. api-design: contract and routes changed together. observability: no new log line. performance: one catalog read. Findings, fixed: the start of a job answered 200, a long revision number broke the list, two routes had no test.

regression: none, this change fixes no fault.
