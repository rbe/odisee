# Odisee

Odisee generates documents: a Grails service fills LibreOffice templates from an XML or JSON request and returns or stores the file.

This project ships as a container image, with a manual publish.

JDK 21, Gradle 8.14.5, and Grails 7.2.4. Every Make target runs Gradle in Podman. The host needs no JDK. The targets that start containers from Gradle give it the Podman socket of the host. `docs/pipeline-rules.md` records this and the other divergences from the pipeline contract.

Fast-forward the local `master` checkout to `origin/master` before new work. Do not merge a feature branch into that checkout.

@.claude/skills/r-project-setup/rules.md
