package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.airportmanagement.application.AirportRepositoryProvider;
import eapli.aicontrol.airportmanagement.application.RegisterAirportService;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

/**
 * Seeds demo airports.
 *
 * Air Control Areas must already exist (handled by {@link AirControlAreaBootstrapper}
 * which runs earlier in {@link AiControlBootstrapper#execute()}). This bootstrapper
 * intentionally does NOT create areas; doing so previously meant the same area was
 * inserted twice with conflicting geographic extents.
 */
public class AirportBootstrapper {

    private final AirportRepository airportRepository =
            AirportRepositoryProvider.get();

    private final AirControlAreaRepository airControlAreaRepository =
            AirControlAreaRepositoryProvider.get();

    private final RegisterAirportService service =
            new RegisterAirportService(airportRepository, airControlAreaRepository);

    public boolean execute() {
        try {

            service.registerAirport(
                    "Porto Airport",
                    "Maia",
                    "OPO",
                    "LPPR",
                    new AirportCoordinates(41.242, -8.678),
                    69.0,
                    "PT_NORTH",
                    "PT"
            );

            service.registerAirport(
                    "Viseu Airport",
                    "Viseu",
                    "VSE",
                    "LPVZ",
                    new AirportCoordinates(40.725, -7.888),
                    628.0,
                    "PT_CENTER",
                    "PT"
            );

            return true;

        } catch (final IllegalArgumentException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}
