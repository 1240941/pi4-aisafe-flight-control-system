package eapli.aicontrol.reporting.domain;

import java.util.Objects;

public final class SimulationViolationSummary {

    private final int simulationsInPeriod;
    private final int simulationsFailed;
    private final int lossOfSeparationEvents;
    private final int predictedConflictEvents;

    public SimulationViolationSummary(final int simulationsInPeriod, final int simulationsFailed,
                                      final int lossOfSeparationEvents, final int predictedConflictEvents) {
        if (simulationsInPeriod < 0 || simulationsFailed < 0
                || lossOfSeparationEvents < 0 || predictedConflictEvents < 0) {
            throw new IllegalArgumentException("violation counters must not be negative");
        }
        this.simulationsInPeriod = simulationsInPeriod;
        this.simulationsFailed = simulationsFailed;
        this.lossOfSeparationEvents = lossOfSeparationEvents;
        this.predictedConflictEvents = predictedConflictEvents;
    }

    public static SimulationViolationSummary empty() {
        return new SimulationViolationSummary(0, 0, 0, 0);
    }

    public int simulationsInPeriod() {
        return simulationsInPeriod;
    }

    public int simulationsFailed() {
        return simulationsFailed;
    }

    public int lossOfSeparationEvents() {
        return lossOfSeparationEvents;
    }

    public int predictedConflictEvents() {
        return predictedConflictEvents;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SimulationViolationSummary that)) {
            return false;
        }
        return simulationsInPeriod == that.simulationsInPeriod
                && simulationsFailed == that.simulationsFailed
                && lossOfSeparationEvents == that.lossOfSeparationEvents
                && predictedConflictEvents == that.predictedConflictEvents;
    }

    @Override
    public int hashCode() {
        return Objects.hash(simulationsInPeriod, simulationsFailed, lossOfSeparationEvents, predictedConflictEvents);
    }
}
