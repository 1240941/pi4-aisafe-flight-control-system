# US003 - Project Structure

## 1. Context

US003 requires an initial project structure that accelerates upcoming work and already supports the chosen technologies, including ANTLR for the Flight DSL.

## 2. Implemented Structure Decisions

- Keep a multi-module Maven structure in `eapli.base` to separate responsibilities.
- Introduce a dedicated `exemplo.dsl` module for Flight DSL grammar and parsing artifacts.
- Configure the ANTLR Maven plugin to generate both listeners and visitors.
- Keep generated parser code isolated from business/domain modules.

## 3. New/Updated Modules

- `exemplo.dsl`
  - Contains ANTLR grammars (`src/main/antlr4`);
  - Produces parser runtime classes as a reusable jar;
- Root parent module
  - Includes `exemplo.dsl` in the reactor build;

## 4. Why This Supports Upcoming User Stories

- US083 (Flight DSL specification and validation) now has a proper technical base.
- Future semantic validation logic can be implemented on top of generated parser/visitor classes.
- The structure avoids mixing DSL concerns into unrelated modules.

## 5. Validation

- The Maven reactor includes the new module.
- ANTLR plugin configuration is in place and versioned.
