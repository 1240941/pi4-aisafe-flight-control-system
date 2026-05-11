package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.application.RegisterAirControlAreaService;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;

/**
 * Seeds initial Air Control Areas.
 */
public class AirControlAreaBootstrapper {

    private final AirControlAreaRepository repository =
            AirControlAreaRepositoryProvider.get();

    private final RegisterAirControlAreaService service =
            new RegisterAirControlAreaService(repository);

    public boolean execute() {
        try {

            service.registerAirControlArea(
                    "PT_NORTH",
                    100.0,
                    40.0, -9.0,
                    42.0, -7.0
            );

            service.registerAirControlArea(
                    "PT_CENTER",
                    100.0,
                    38.5, -9.5,
                    40.2, -7.2
            );

            service.registerAirControlArea(
                    "PT_SOUTH",
                    100.0,
                    36.8, -9.5,
                    38.5, -7.5
            );

            return true;

        } catch (final IllegalArgumentException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}