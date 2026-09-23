package eapli.aicontrol.aircraftmodelmanagement.domain;

import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EngineCompatibilityPolicyTest {

    private final EngineCompatibilityPolicy policy = new EngineCompatibilityPolicy();

    @Test
    void returnsFalseWhenAnyArgumentIsNull() {
        assertFalse(policy.isCompatible(null, EngineType.TURBOFAN));
        assertFalse(policy.isCompatible(AircraftType.PASSENGER, null));
    }

    @Test
    void passengerAndMixedAcceptJetEnginesOnly() {
        assertTrue(policy.isCompatible(AircraftType.PASSENGER, EngineType.TURBOFAN));
        assertTrue(policy.isCompatible(AircraftType.PASSENGER, EngineType.TURBOJET));
        assertFalse(policy.isCompatible(AircraftType.MIXED, EngineType.TURBOPROP));
    }

    @Test
    void cargoAcceptsAllEngineTypes() {
        assertTrue(policy.isCompatible(AircraftType.CARGO, EngineType.TURBOPROP));
    }
}
