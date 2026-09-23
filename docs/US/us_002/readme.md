# US002 - Project Repository

## 1. Context

US002 requires using the defined GitHub repository and setting up tooling that supports project management and traceability.

## 2. Repository Setup Guidelines

- Use the team GitHub repository as the single source of truth.
- Keep project artifacts versioned together (code, diagrams, documentation, scripts).
- Organize technical documentation under `docs/` by user story.
- Keep commit history frequent and meaningful.

## 3. Project Management Practices in Repository

- Use user stories as the main planning unit.
- Link implementation and documentation by US identifier.
- Keep incremental delivery visible through commits and pull requests.

## 4. Current Repository State

- Multi-module Maven project is in place under `eapli.base`.
- Initial documentation structure is present under `docs/`.
- US003 foundation (project structure + ANTLR-ready module) is implemented and documented.

## 5. Next Improvements

- Keep script paths and Maven module names in sync when the reactor changes (see **`US005`**).

## 6. CI (US004)

- Continuous integration is documented under [`us_004`](../us_004/readme.md).
- The workflow file is `.github/workflows/maven.yml`.
- Maintain weekly meeting records with delivered content and next goals.
