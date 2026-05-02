package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.airportmanagement.application.H2AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.application.H2AirportRepository;
import eapli.aicontrol.airportmanagement.application.RegisterAirportService;
import eapli.aicontrol.airportmanagement.domain.AirControlArea;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.airportmanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

public class AirportBootstrapper {
    private final AirportRepository airportRepository = new H2AirportRepository();
    private final AirControlAreaRepository airControlAreaRepository = new H2AirControlAreaRepository();
    private final RegisterAirportService service = new RegisterAirportService(airportRepository, airControlAreaRepository);

    public boolean execute() {
        try {
            airControlAreaRepository.save(new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0));
            airControlAreaRepository.save(new AirControlArea("PT_CENTER", 38.5, -9.5, 40.2, -7.2));

            service.registerAirport("Porto Airport", "Maia", "OPO", "LPPR",
                    new AirportCoordinates(41.242, -8.678), 69.0, "PT_NORTH", "PT");
            service.registerAirport("Viseu Airport", "Viseu", "VSE", "LPVZ",
                    new AirportCoordinates(40.725, -7.888), 628.0, "PT_CENTER", "PT");
            return true;
        } catch (final IllegalArgumentException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}
