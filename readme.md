# Project AIControl

## 1. Description of the Project

AIControl is a flight management and simulation platform designed for AISafe to modernize global air traffic control through a scalable architecture. 
Built using Domain-Driven Design (DDD), the system integrates Java-based back-office management for aircraft and infrastructure with a custom ANTLR Domain-Specific Language (DSL) for formal flight plan validation and processing. 
Its core features:
 - multi-process C simulation engine that utilizes classical mechanics to model aircraft physics and environmental influences
 - strict requirement of 90% unit test coverage maintained for all domain and controller packages
 - automated builds, testing, and deployments managed via GitHub Actions and Maven

## 2. Planning and Technical Documentation

See: [Planning and Technical Documentation](docs/readme.md)

## 3. How to Build

From the repository root:

```bash
cd eapli.base
./build-all.sh
```

On Windows, use `build-all.bat` instead. For a full check matching CI (tests, JaCoCo rules where configured), use `./quickbuild.sh` or `quickbuild.bat`. See [`docs/us_005/readme.md`](docs/US/us_005/readme.md).

## 4. How to Execute Tests

```bash
cd eapli.base
mvn -B verify
```

Or `./quickbuild.sh` / `quickbuild.bat`, which runs `verify` and refreshes `target/dependency/` for the console scripts.

## 5. How to Run

After a successful `build-all` (or `quickbuild`), from `eapli.base`:

- **Linux / macOS / WSL:** `./run-backoffice.sh`, `./run-user.sh`, `./run-other.sh`, or `./run-bootstrap.sh`
- **Windows:** `run-backoffice.bat`, `run-user.bat`, etc.

Details and validation steps: [`docs/us_005/readme.md`](docs/US/us_005/readme.md).

## 6. How to Install/Deploy into Another Machine (or Virtual Machine)

Deployment is intended to work on a **Unix-like** environment (Linux VM, bare-metal server, or **WSL** on Windows), as required by the project. The continuous integration pipeline runs on **Ubuntu** with **JDK 21** and **Maven**, which is a good reference for what to install on the target machine.

1. **Install prerequisites** on the target machine (physical or virtual):
   - **Git** (to clone the repository).
   - **JDK 21** (or a compatible distribution such as Temurin).
   - **Apache Maven** (3.9+ recommended) available on `PATH`.

2. **Clone** this repository on the machine and open a terminal in the project root (the folder that contains `eapli.base`).

3. **Build** the Java solution from the Maven aggregator (not from the repository root, which has no `pom.xml`):
   ```bash
   cd eapli.base
   mvn clean verify
   ```
   A successful build produces runnable artifacts under each module’s `target/` directory and runs the same checks as CI (including tests and JaCoCo rules where configured).

4. **Configure runtime** if needed: copy or adjust `application.properties` (and any datasource or persistence settings) for the environment you are deploying to, following the same conventions used in development.

5. **Run** the desired application(s) with the run scripts in `eapli.base` (see [`docs/us_005/readme.md`](docs/US/us_005/readme.md) and `eapli.base/README.md`), depending on which component you are deploying.

Using a **virtual machine** is the same process: provision a Linux VM (e.g. Ubuntu Server), install the prerequisites, clone the repo, and run the steps above over SSH or the VM console.

## 7. How to Generate PlantUML Diagrams

To generate PlantUML diagrams for documentation, execute the script (for the moment, only for Linux/Unix/macOS).
To execute it in a Windows environment, use the Git Bash terminal.

```bash
./generate-plantuml-diagrams.sh
```
