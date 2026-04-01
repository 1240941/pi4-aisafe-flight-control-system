# US005 - Build, Run, and Deploy Scripts (Unix)

## 1. Context

US005 adds **Unix-compatible** automation under `eapli.base/` for **AIControl** (the product described in the repository root `readme.md`): build helpers, console launchers, a prerequisite check, and a **smoke** script aligned with CI, so a Linux VM or **WSL** is not limited to Windows `.bat` files.

**Technical naming:** the Java/Maven tree still uses the **EAPLI course base** identifiers (`groupId` **`eapli`**, aggregator **`exemplo`**, modules like **`exemplo.app.*`**, packages **`eapli.exemplo…`**). Scripts and classpath entries **must** match those names until the team renames coordinates and packages. That is infrastructure inherited from the template, not the product name.

## 2. Prerequisites (target machine)

- **JDK 21** on `PATH` (project parent POM uses release 21; CI uses Temurin).
- **Apache Maven** 3.9+ on `PATH`.
- Clone the repository and work from **`eapli.base`** (Maven aggregator; the repository root has no `pom.xml`).

After clone on Linux/macOS, if scripts are not executable:

```bash
cd eapli.base
chmod +x *.sh
```

## 3. Build scripts

| Script | Purpose |
|--------|---------|
| `build-all.sh` | `mvn package` + `dependency:copy-dependencies` (fast path to refresh JARs and `target/dependency/` for run scripts). |
| `rebuild-all.sh` | Same as `build-all.sh clean`. |
| `quickbuild.sh` | `mvn verify` + `dependency:copy-dependencies` — **same lifecycle depth as CI** (`verify`), plus dependencies for consoles. |
| `preflight.sh` | Fails fast if `java` / `mvn` are missing; prints versions. |
| `smoke-unix.sh` | `preflight.sh` then `quickbuild.sh` — recommended once per environment or after toolchain changes. |
| `deploy-unix.sh` | Same as `smoke-unix.sh` (verify on the host before running a console). |

Windows equivalents remain **`build-all.bat`**, **`rebuild-all.bat`**, **`quickbuild.bat`** (Maven `-D` flags corrected; obsolete `checkstyle:checkstyle-aggregate` removed from `build-all.bat` because it is not configured in the POM).

## 4. Run scripts (after a build)

Run from **`eapli.base`**. Each script checks that the module JAR exists, then starts the matching `main` with `target/dependency/*` on the classpath.

| Script | Application |
|--------|-------------|
| `run-backoffice.sh` | Backoffice console |
| `run-user.sh` | Utente (user) console — JAR name comes from Maven **`artifactId`** `exemplo.app.utente.console`; main class `UtenteApp` |
| `run-other.sh` | Other console |
| `run-bootstrap.sh` | Bootstrap / demo data |

Typical sequence on a new VM:

```bash
cd eapli.base
./deploy-unix.sh
./run-backoffice.sh
```

## 5. Validation

- `./preflight.sh` exits 0 with JDK and Maven visible.
- `./smoke-unix.sh` completes with **BUILD SUCCESS** (same expectation as **`mvn -B verify`** in **`eapli.base`**).
- `./run-backoffice.sh` (or another run script) starts after `./build-all.sh` without missing-JAR errors.

## 6. Traceability

- Repository practices: **`US002`** ([`../us_002/readme.md`](../us_002/readme.md)).
- CI parity: **`US004`** ([`../us_004/readme.md`](../us_004/readme.md)) — workflow runs `mvn -B verify` from `eapli.base`.
- Project overview and VM context: root [`readme.md`](../../../readme.md).
