package eapli.aicontrol.flightplanmanagement.domain;

import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class FlightPlanOrmTest {

    @Test
    void flightPlanIsNotJpaEntityAfterPersistenceDecoupling() {
        assertFalse(FlightPlan.class.isAnnotationPresent(Entity.class));
    }
}
