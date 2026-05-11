package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.airportmanagement.application.AirportRepositoryProvider;
import eapli.aicontrol.airportmanagement.application.RegisterAirportService;
import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

public class AirportBootstrapper {

    private final AirportRepository airportRepository =
            AirportRepositoryProvider.get();

    private final AirControlAreaRepository airControlAreaRepository =
            AirControlAreaRepositoryProvider.get();

    private final RegisterAirportService service =
            new RegisterAirportService(airportRepository, airControlAreaRepository);

    public boolean execute() {
        try {

            airControlAreaRepository.save(
                    new AirControlArea(
                            "PT_NORTH",
                            40.0, -9.0,
                            42.0, -7.0,
                            100.0
                    )
            );

            airControlAreaRepository.save(
                    new AirControlArea(
                            "PT_CENTER",
                            38.5, -9.5,
                            40.2, -7.2,
                            100.0
                    )
            );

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