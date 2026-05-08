package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.airtransportcompanymanagement.application.AirTransportCompanyRepositoryProvider;
import eapli.aicontrol.airtransportcompanymanagement.application.RegisterAirTransportCompanyService;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;

public class AirTransportCompanyBootstrapper {
    private final AirTransportCompanyRepository repository = AirTransportCompanyRepositoryProvider.get();
    private final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);

    public boolean execute() {
        try {
            service.registerAirTransportCompany("TAP Air Portugal", "PT");
            service.registerAirTransportCompany("Lufthansa", "DE");
            return true;
        } catch (final IllegalArgumentException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}