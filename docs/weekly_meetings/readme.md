# Weekly Meetings Log

This document records weekly team meetings.  
Each week must include:

- Content added/completed during that week.
- Goals defined for the following week.

---

## Week 1 (20/03)

### Contents Added This Week

- **`US010` (started)**:
  - Initial domain modeling work was initiated.
  - Core domain concepts and relationships began to be identified for DDD alignment.
  - First modeling artifacts were prepared as a basis for refinement in the next iterations.
- **`US002` (completed)**:
  - Repository/documentation organization was consolidated.
  - User-story documentation structure under `docs/` was stabilized and made consistent.
  - Project-level documentation index was adjusted to point to available artifacts.
- **`US003` (started)**:
  - Project structure was evolved to support upcoming stories and technologies.
  - ANTLR support setup was introduced through a dedicated DSL module in the Maven reactor.
  - Initial Flight DSL grammar scaffold was added to establish the technical baseline.

### Goals for Next Week

- **Continue `US010`**:
  - Refine the domain model and document key aggregates/entities/value objects.
  - Improve model consistency and traceability to requirements.
- **Finish `US001`**:
  - Finalize technical constraints documentation with explicit compliance evidence.
- **Finish `US003`**:
  - Consolidate structure documentation and ensure all module-level decisions are clear and validated.
- **Finish `US004`**:
  - Implement and document CI workflow with compile/test automation in GitHub Actions.
- **Finish `US005`**:
  - Add and document build/run/deploy scripts for Unix-compatible environments.

---

## Week 2 (30/03)

### Contents Added This Week

- **`US001` (progress)**:
  - Technical constraints documentation was added and the project structure is reflected in the root `readme.md` for easier navigation.
- **`US003` (completed)**:
  - Maven reactor setup and user-story documentation were finalized; the readme was refined where needed (including issue references).
- **`US004` (completed)**:
  - Continuous integration was delivered via GitHub Actions (`maven.yml`), together with POM and `.gitignore` fixes (including ignoring `target/`); the readme includes Virtual Machine deployment context.
- **`US010` (progress)**:
  - The domain model was extended (`AircraftModel` and scaffolding for further aggregates); PlantUML, SVG exports, and readme were updated through iterations on simulation / `SimulationReport`, followed by simplification of the simulation portion of the model.
- **`US011` (progress)**:
  - Aggregate justification document (`docs/us_011/readme.md`) was started: structure and **AircraftModel** scenario (invariant, diagram, explanation) are in place; most other aggregates still have empty placeholders (scenario, invariant, diagram, explanation).
- **Team process**:
  - Weekly meetings log was added under `docs/weekly_meetings/` and the project `readme.md` was updated alongside the deliverables above.

### Goals for Next Week

- **Finish `US001`**:
  - Finalize technical constraints documentation with explicit compliance evidence and review as a team.
- **Finish `US005`**:
  - Add and document build/run/deploy scripts for Unix-compatible environments and smoke-test them once.
- **Finish `US010`**:
  - Freeze the domain model for the sprint: align `DM.puml`, SVG, and readme with the latest decisions and confirm traceability to the backlog.
- **Finish `US011`**:
  - Complete aggregate justification for every aggregate listed in `docs/us_011/readme.md`: write scenario, invariant, diagram reference (SVG or equivalent), and explanation for each, consistent with `docs/us_010/puml/DM.puml`.

---

## Week 3 (04/04)

### Contents Added This Week

- **`US001` (completed)**:
  - Technical constraints documentation was finalized with compliance evidence and team review; deliverable aligned with first-sprint expectations.
- **`US005` (completed)**:
  - Build, run, and deploy scripts for Unix-compatible environments were completed, documented under `docs/US/us_005/readme.md`, and smoke-tested as agreed for the sprint.
- **`US010` (completed)**:
  - Domain model was frozen for the sprint: `docs/US/us_010/puml/DM.puml`, SVG exports, and `docs/US/us_010/readme.md` were aligned with the latest DDD decisions and backlog traceability.
- **`US011` (completed)**:
  - Aggregate justification was finished for the aggregates in `docs/US/us_011/readme.md` (scenario, invariant, diagram via `svg/*.svg`, explanation), with sequence diagrams in `docs/US/us_011/puml/` updated and SVGs regenerated where applicable.
- **Team process**:
  - First-sprint package was closed out: `docs/weekly_meetings/readme.md` updated, `docs/global-artifacts/team-composition.md` maintained, and `docs/readme.md` adjusted (including the integrity declaration link under Declarations).

### Goals for Next Week

- **Prepare Sprint 2**:
  - Define the sprint goal, backlog items, and ownership for **Sprint 2** before coding starts.
  - Align scope with the course PO / forum rules and refresh the board or internal task list.
  - List technical and documentation dependencies so Sprint 2 starts without blocking gaps.

---

## Week 4 (19/04)

### Contents Added This Week

- **Sprint 1 closure and presentation**:
  - Sprint 1 presentations were prepared and delivered.
  - Team wrap-up was completed with feedback capture for the next sprint cycle.
- **Sprint 2 kickoff analysis**:
  - New requirements were analyzed as a team to identify scope, dependencies, and priority.
  - Initial alignment was done against the updated backlog and expected deliverables.

### Goals for Next Week

- **Task distribution**:
  - Break down Sprint 2 work into concrete tasks and assign ownership across the team.
  - Confirm sequencing/dependencies to reduce blocking between stories.
- **Start EAPLI implementation work**:
  - Begin implementation of selected EAPLI user stories.
  - Produce initial analysis/design artifacts and open the first implementation PRs/issues accordingly.

---

## Week 5 (01/06)

### Contents Added This Week

- **`US042`**:
  - Domain model, class diagram, and sequence diagram committed.
  - Fixtures CSV, acceptance tests, and minimal implementation committed.
- **`US043`**:
  - Analysis and DM update in global artifacts committed.
  - Design, implementation, and tests committed.
- **`US073`**:
  - Analysis, design, implementation, and test corrections committed.
- **`US074`**:
  - Analysis, design diagrams, and readme committed.
- **`US075`**:
  - Domain model, readme, class and sequence diagrams, design corrections, implementation, and tests committed.
- **`US080`**:
  - Analysis and design committed.
- **`US085`**:
  - Analysis and design (class + sequence diagrams) committed.
- **`US121`**:
  - Integration with `eapli.base` and readme update committed.
- **Backoffice / shared fixes**:
  - Weather data and airport aggregate corrections committed.
  - Console UI adjustments (coordinates, disable/enable user flow) committed.

### Goals for Next Week


- **`US085`**:
  - Start implementation from the approved analysis and design.
- **`US074`**:
  - Move from documentation to implementation.
- **Sprint 3 (remaining scope)**:
  - Continue owned user stories according to the Sprint 3 backlog.
  - Flag dependencies early when stories share the same modules or persistence layer.

---