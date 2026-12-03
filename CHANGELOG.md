# Changelog

## [0.1.0](https://github.com/itpd-absolute-cinema/llm-module-gateway/releases/tag/v0.1.0) - 2026-10-25

### Added

- Standalone Python gateway prototype with OpenAI-compatible non-streaming text chat, five middleware plugins, and a local demonstration provider.
- Separately authorized plugin-management API for uploading, configuring, ordering, enabling, disabling, and deleting plugins. Changes take effect after restart; GET reports running configuration and pending-restart flags.
- API reference and OpenAPI snapshot, with documented error responses and headers.
- Functional and quality requirements, architecture decisions, and plugin-management documentation.

### Changed

- Group documentation into six top-level menus with individual requirements, decisions, and assumptions in the navigation.

### Fixed

- OpenAPI validation responses now describe the actual HTTP 400 contract instead of FastAPI's automatic 422 response; non-TOML plugin options retain HTTP 422.

## [0.2.0](https://github.com/itpd-absolute-cinema/llm-module-gateway/releases/tag/v0.2.0) - 2026-10-31

### Added

- CLI implementation providing a command-line interface for interacting with the LLM Gateway system.
- LLM Gateway functionality, integrating the core gateway components and supporting the system's request-processing workflow.
- Plugin Manager implementation, enabling plugin management through the dedicated management interface.
- Docker-based local development environment with Docker Compose for simplified project setup and execution.
- Automated tests covering the implemented functionality and core system components.
- Continuous Integration pipeline with automated test execution.
- Virtual machine deployment of the integrated system.
- Updated project documentation covering the implemented components, setup instructions, and development workflows.

### Changed

- Integrated the CLI, Gateway, and Plugin Manager into a functional system.
- Improved project configuration and startup procedures to support consistent local development and deployment.
- Expanded and updated technical documentation to reflect the current system implementation.

### Fixed

- Addressed issues identified during implementation and integration of the system components.
- Improved application startup and configuration consistency across local and deployed environments.

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- UT-01 onboarding study design, surveys, consent, recruitment and analysis plans, and the QR-07 manual usability check.
- A staging-only study CLI that records gateway-call outcomes without request bodies or credentials, with offline checks for its logging and probe behavior.
- Publishing a GitHub release builds all three application images with the release's Git tag, usable as `IMAGE_TAG`; release builds do not overwrite `latest` from `main`.

### Fixed

- Gateway Prometheus metrics are available at `/actuator/prometheus` on the internal management port for the configured scrape job.

## [0.6.0] - 2026-11-08

### Added

- Analytics ADR (ADR-004) and observability ADR (ADR-005) accepted.
- Prometheus and Grafana added to the Container View as external systems the team self-hosts and does not build.
- QR-06 (Maintainability / Analysability) added with a deployed test that runs against staging.
- `docs/observability.md` with SLI-01 (Active) and SLI-02 (Planned).
- `docs/deployment.md` now carries `## Analytics Pipeline` and `## Observability Pipeline`.

## [0.8.0] - 23.11.2026

### Added

- UT-01 results with the three counted sessions, findings, and triage.
- `docs/configuration-plan.md` with 9 Active `CFG-nn` items across five groups.
- `reports/week-08/cm-evaluation.md` with four local goals and the first change.
- Configuration glossary terms and risks.
- Web admin UI - major update with all features for admins collected inside a gorgeous application!

### Changed

- The testing plan records QR-07 QRT-01 as `Fails`.
- `AGENTS.md` links the configuration plan.
- `code/admin-ui` (NEW)
