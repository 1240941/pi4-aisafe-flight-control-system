package eapli.aicontrol.airtransportcompanymanagement.application;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class RegisterAirTransportCompanyController {
    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final RegisterAirTransportCompanyService service;

    public RegisterAirTransportCompanyController() {
        this(AirTransportCompanyRepositoryProvider.get());
    }

    RegisterAirTransportCompanyController(final AirTransportCompanyRepository repository) {
        this.service = new RegisterAirTransportCompanyService(repository);
    }

    public AirTransportCompany registerAirTransportCompany(final String companyName, final String countryIsoCode) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        return service.registerAirTransportCompany(companyName, countryIsoCode);
    }
}