package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.application.RegisterAirControlAreaService;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;

/**
 * Seeds initial Air Control Areas.
 *
 * Corner convention: ({@code southWestLat}, {@code southWestLon}, {@code northEastLat}, {@code northEastLon}).
 * Idempotent via explicit existence check (avoids relying on exception flow).
 */
public class AirControlAreaBootstrapper {

    private final AirControlAreaRepository repository =
            AirControlAreaRepositoryProvider.get();

    private final RegisterAirControlAreaService service =
            new RegisterAirControlAreaService(repository);

    public boolean execute() {
        try {
            seed("PT_NORTH",
                    100.0,
                    40.0, -9.0,
                    42.0, -7.0);

            seed("PT_CENTER",
                    100.0,
                    38.5, -9.5,
                    40.2, -7.2);

            seed("PT_SOUTH",
                    100.0,
                    36.8, -9.5,
                    38.5, -7.5);

            return true;

        } catch (final Exception ex) {
            return false;
        }
    }

    private void seed(final String areaCode,
                      final double minFuel,
                      final double southWestLat, final double southWestLon,
                      final double northEastLat, final double northEastLon) {
        if (repository.existsByAreaCode(areaCode)) {
            return;
        }
        service.registerAirControlArea(
                areaCode,
                minFuel,
                southWestLat, southWestLon,
                northEastLat, northEastLon
        );
    }
}
