package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.fleetmanagement.application.FleetAircraftRepositoryProvider;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;

import java.time.LocalDate;

/**
 * Sample fleet rows for demonstration (US072). Requires {@link AircraftModelBootstrapper} and company ALSafe.
 */
public class FleetBootstrapper {
    private final FleetAircraftRepository repository = FleetAircraftRepositoryProvider.get();

    public boolean execute() {
        try {
            seedPlane("CS-ALS01", "ALSafe", "737-800", "Boeing", 189,
                    LocalDate.of(2015, 3, 10), OperationalStatus.ACTIVE);
            seedPlane("CS-ALS02", "ALSafe", "737-800", "Boeing", 189,
                    LocalDate.of(2005, 8, 20), OperationalStatus.MAINTENANCE);
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }

    private void seedPlane(final String registration, final String company, final String model, final String maker,
                           final int capacityFromModel, final LocalDate manufactureDate, final OperationalStatus status) {
        try {
            repository.save(new FleetAircraft(registration, company, model, maker,
                    capacityFromModel, manufactureDate, status,
                    "PT", "CFM56-7B", "CFM International",
                    capacityFromModel, 0, 0));
        } catch (final IllegalArgumentException ex) {
            // idempotent bootstrap
        }
    }
}
