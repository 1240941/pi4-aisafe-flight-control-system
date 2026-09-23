# US004 - Continuous Integration

## 1. Context

US004 requires **continuous integration** on the team GitHub repository: every change on the protected branch should be **compiled and tested** automatically so the project stays in a verifiable state without relying on a single developer machine.

## 2. Implemented CI Decisions

- Use **GitHub Actions** with workflow **`.github/workflows/maven.yml`** (job name **Java CI**).
- Run the Maven reactor from **`eapli.base`** as the working directory.
- Use **JDK 21** (Eclipse Temurin) on **ubuntu-latest**, consistent with the parent POM compiler settings.
- Run **`mvn -B verify`** so the full lifecycle through **`verify`** executes (including tests and JaCoCo where configured).
- Enable **Maven dependency caching** via **`actions/setup-java`** (`cache: maven`).
- Upload **JaCoCo HTML reports** as a workflow artifact (**`jacoco-reports`**, paths under `eapli.base/**/target/site/jacoco/`) for inspection when builds succeed.

## 3. Workflow Triggers

- The workflow is configured for **`push`** to **`main`** (extend with `pull_request` or `master` if the team needs it).

## 4. Local Equivalence

- From the repository root:

```text
cd eapli.base
mvn -B verify
```

- Use **JDK 21** locally to match CI.

## 5. JaCoCo Coverage Gate (`exemplo.core`)

- The parent POM **`eapli.base/pom.xml`** defines **`skipCoverageGate`** (default **`true`**).
- **`exemplo.core`** configures JaCoCo **`check`** on **`verify`**: when the gate is **not** skipped, it enforces **≥ 90% line coverage** on **`eapli/exemplo/**/domain/**`** and **`eapli/exemplo/**/application/**`** (see that module’s POM).
- To run the gate locally: **`mvn -B verify -DskipCoverageGate=false`** from **`eapli.base`**.
- CI uses the same **`mvn -B verify`** as above; the gate is active only if **`skipCoverageGate`** is set to **`false`** in the POM or passed on the command line in the workflow.

## 6. Validation

- A green run on **GitHub Actions** after pushing to **`main`** confirms CI is wired correctly.
- Locally, **`mvn -B verify`** in **`eapli.base`** must succeed before relying on the remote build.
- If dependency resolution fails on the runner, ensure repository URLs and credentials (if any) match those used on developer machines.
- **Traceability:** repository practices in **`US002`** ([`../us_002/readme.md`](../us_002/readme.md)); transversal constraints in **`US001`** ([`../us_001/readme.md`](../us_001/readme.md)).
