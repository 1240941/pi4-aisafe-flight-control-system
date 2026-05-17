package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.airtransportcompanymanagement.application.AirTransportCompanyRepositoryProvider;
import eapli.aicontrol.airtransportcompanymanagement.application.RegisterAirTransportCompanyService;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;

public class AirTransportCompanyBootstrapper {
    private final AirTransportCompanyRepository repository = AirTransportCompanyRepositoryProvider.get();
    private final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);

    public boolean execute() {
        try {
            safeRegister("TAP Air Portugal", "PT");
            safeRegister("Lufthansa", "DE");
            safeRegister("AISafe", "PT");
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }

    private void safeRegister(final String companyName, final String countryIsoCode) {
        if (repository.existsByCompanyName(companyName)) {
            return;
        }
        try {
            service.registerAirTransportCompany(companyName, countryIsoCode);
        } catch (final IllegalArgumentException ex) {
            // idempotent bootstrap
        }
    }
}
