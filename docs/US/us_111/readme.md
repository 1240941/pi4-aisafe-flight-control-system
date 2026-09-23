# US111 – Generate Simulation Report

## 1. Context

US111 introduces the capability for a Flight Control Operator (FCO) to generate a simulation report summarizing the results produced by the flight simulation system.

The simulation is executed by the external C-based simulator integrated into the Flight Plan Validation subsystem. Once the simulation completes, the system must generate a report file containing the execution outcome of all simulated flights, detected safety violations, and the final validation result.

The generated report provides the Flight Control Operator with the information required to determine whether the scheduled flights are safe to execute.

---

## 1.1 List of Issues

### Analysis

* determine which simulation results must be included in the report;
* identify how flight execution status is extracted from simulator output;
* determine how safety violations are represented;
* define report storage location and format;
* determine validation pass/fail criteria.

### Design

* report generation must be separated from simulation execution;
* simulation output must be parsed and consolidated;
* report generation must persist results in a file;
* controller must enforce Flight Control Operator authorization;
* safety violations must include timestamps and positions.

### Implementation

* SimulationReportParser reused from simulation validation subsystem;
* dedicated report generation service introduced;
* report writer component responsible for file persistence;
* authorization enforced through AuthorizationService.

### Test

* report generation success;
* report generation with safety violations;
* validation pass scenario;
* validation fail scenario;
* report file creation and persistence.

---

# 2. Requirements

## User Story

**US111**

As a Flight Control Operator, I want to receive a summary of the simulation results so that I can determine if the programmed flights are safe to run.

---

## Acceptance Criteria

### AC1 – Report Generation

* The system must generate a report and store it in a file;
* Generated reports must remain available for consultation after execution.

### AC2 – Flight Summary

The report shall include:

* total number of simulated flights;
* execution status of each flight;
* overall simulation outcome.

### AC3 – Safety Violations

If safety violations occur, the report shall include:

* timestamp of the violation;
* position where the violation occurred;
* description of the violation.

### AC4 – Validation Result

The report shall clearly indicate:

* PASS when all flights satisfy safety requirements;
* FAIL when one or more safety violations occur.

### AC5 – Authorization

* Only authenticated Flight Control Operators may generate simulation reports;
* Unauthorized users must be denied access.

### AC6 – Persistence

* Reports shall be stored in the filesystem;
* Existing reports must not be overwritten;
* Report filenames must uniquely identify each simulation execution.

---

# 3. Analysis

## Main Analysis Conclusions

* Flight simulation is performed by an external C simulator;
* The simulator produces a `simulation_report.txt` file;
* Simulation results are parsed by `SimulationReportParser`;
* Safety violations are identified through simulator output;
* Report generation is a read-only operation over simulation results;
* The generated report serves as the final safety validation artifact.

---

## Constraints

* simulation results originate exclusively from the C simulator;
* only Flight Control Operators may generate reports;
* reports must be persisted as files;
* report generation shall not modify flight plans;
* safety violations must include timestamp and position information.

---

# 4. Design

## Adopted Solution

* Controller validates authentication and authorization;
* Service gathers simulation information and builds the report contents;
* Parser extracts simulation results from the simulator output file;
* Writer persists the generated report to the filesystem;
* Generated reports summarize flight execution and safety findings.

---

# 4.1 Realization

## Class Diagram (CD)

```plantuml
@startuml
skinparam style strictuml
skinparam linetype ortho
hide empty members

title Class Diagram (CD) - US111 Generate Simulation Report

package "eapli.aicontrol.flightplanvalidation.application" {

    class GenerateSimulationReportController {
        - service : GenerateSimulationReportService
        + generateReport()
    }

    class GenerateSimulationReportService {
        + generate()
    }
}

package "eapli.aicontrol.flightplanvalidation.infrastructure" {

    class SimulationReportParser {
        + parse(reportPath)
    }

    class SimulationSummaryReportWriter {
        + write(report)
    }
}

package "eapli.aicontrol.flightplanvalidation.domain" {

    class SimulationSummaryReport {
        + generatedAt()
        + totalFlights()
        + passed()
    }

    class SafetyViolation {
        + timestamp()
        + latitude()
        + longitude()
        + description()
    }

    class FlightExecutionStatus {
        + flightDesignator()
        + status()
    }
}

package "eapli.aicontrol.flightplanvalidation.ports" {

    class PhysicsValidationResult {
        + success()
        + issues()
    }
}

GenerateSimulationReportController --> GenerateSimulationReportService
GenerateSimulationReportService --> SimulationReportParser
GenerateSimulationReportService --> SimulationSummaryReportWriter
GenerateSimulationReportService --> PhysicsValidationResult

SimulationSummaryReport *-- SafetyViolation
SimulationSummaryReport *-- FlightExecutionStatus

@enduml
```

---

## Sequence Diagram (SD)

```plantuml
@startuml
skinparam shadowing false
skinparam monochrome true

actor "Flight Control\nOperator" as FCO

participant ":GenerateSimulationReportController" as Ctrl
participant ":AuthorizationService" as Authz
participant ":GenerateSimulationReportService" as Svc
participant ":SimulationReportParser" as Parser
participant ":SimulationSummaryReportWriter" as Writer

FCO -> Ctrl : generateReport()
activate Ctrl

Ctrl -> Authz : ensureAuthenticatedUserHasAnyOf(FCO)
activate Authz
Authz --> Ctrl : authorized
deactivate Authz

Ctrl -> Svc : generate()
activate Svc

Svc -> Parser : parse(simulation_report.txt)
activate Parser
Parser --> Svc : simulation results
deactivate Parser

Svc -> Writer : write(report)
activate Writer
Writer --> Svc : report file path
deactivate Writer

Svc --> Ctrl : report file path
Ctrl --> FCO : display generated report location

deactivate Svc
deactivate Ctrl

@enduml
```

---

# 5. Testing

## Expected Test Scenarios

### Controller Tests

* Flight Control Operator can generate report successfully;
* unauthorized users are rejected;
* controller delegates generation to service;
* generated file path is returned correctly.

### Service Tests

* report generated when simulation passes;
* report generated when simulation fails;
* safety violations are included correctly;
* total flight count is calculated correctly;
* report file is persisted successfully.

### Parser Tests

* PASS validation correctly detected;
* FAIL validation correctly detected;
* safety violations extracted from simulator output;
* missing report file handled correctly.

### Integration Tests

* simulator output is parsed successfully;
* report file is generated after simulation execution;
* generated report contents match simulator results;
* multiple reports can coexist without overwriting previous reports.

---

# 6. Notes

US111 is a reporting use case.

No modifications are performed on existing aggregates.

The use case relies on:

* ProcessFlightSimulatorAdapter;
* SimulationReportParser;
* PhysicsValidationResult;
* ValidationIssue;
* filesystem persistence.

The generated report serves as the final validation artifact used by Flight Control Operators to determine whether the scheduled flight plan is safe to execute.
