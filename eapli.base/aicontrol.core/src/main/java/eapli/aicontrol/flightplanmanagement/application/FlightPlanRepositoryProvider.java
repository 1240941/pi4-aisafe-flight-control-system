package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public final class FlightPlanRepositoryProvider {

    private FlightPlanRepositoryProvider() {
    }

    public static FlightPlanRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("flightPlans");
            return (FlightPlanRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException(
                    "Unable to load FlightPlan repository from configured RepositoryFactory", ex);
        }
    }
}
