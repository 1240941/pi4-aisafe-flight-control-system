package eapli.aicontrol.flightplanvalidation.ports;

/**
 * Port for the SCOMP C flight physics simulator (AC3).
 */
public interface CPhysicsValidationAdapter {

    PhysicsValidationResult testFlight(PhysicsValidationInput input);
}
