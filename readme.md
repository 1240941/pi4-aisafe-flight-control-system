# Project AIControl

## 1. Description of the Project

AIControl is a flight management and simulation platform designed for AlSafe to modernize global air traffic control through a scalable architecture. 
Built using Domain-Driven Design (DDD), the system integrates Java-based back-office management for aircraft and infrastructure with a custom ANTLR Domain-Specific Language (DSL) for formal flight plan validation and processing. 
Its core features:
 - multi-process C simulation engine that utilizes classical mechanics to model aircraft physics and environmental influences
 - strict requirement of 90% unit test coverage maintained for all domain and controller packages
 - automated builds, testing, and deployments managed via GitHub Actions and Maven

## 2. Planning and Technical Documentation

See: [Planning and Technical Documentation](docs/readme.md)

## 3. How to Build

*To Do*

## 4. How to Execute Tests

*To Do*

## 5. How to Run

*To Do*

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

5. **Run** the desired application(s) with `java -jar` or the project’s run scripts (see `eapli.base/README.md` for module-specific scripts such as backoffice or user console), depending on which component you are deploying.

Using a **virtual machine** is the same process: provision a Linux VM (e.g. Ubuntu Server), install the prerequisites, clone the repo, and run the steps above over SSH or the VM console.

## 7. How to Generate PlantUML Diagrams

To generate PlantUML diagrams for documentation, execute the script (for the moment, only for Linux/Unix/macOS).
To execute it in a Windows environment, use the Git Bash terminal.

```bash
./generate-plantuml-diagrams.sh
```
