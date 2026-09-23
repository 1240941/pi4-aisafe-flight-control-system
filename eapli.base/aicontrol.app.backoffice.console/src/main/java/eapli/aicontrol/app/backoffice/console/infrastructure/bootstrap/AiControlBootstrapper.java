package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

public class AiControlBootstrapper {
    private final UserRepository userRepository = PersistenceContext.repositories().users();
    private final EngineModelBootstrapper engineModelBootstrapper = new EngineModelBootstrapper();
    private final AircraftModelBootstrapper aircraftModelBootstrapper = new AircraftModelBootstrapper();
    private final AirportBootstrapper airportBootstrapper = new AirportBootstrapper();
    private final AirTransportCompanyBootstrapper airTransportCompanyBootstrapper = new AirTransportCompanyBootstrapper();
    private final UserBootstrapper userBootstrapper = new UserBootstrapper();
    private final FleetBootstrapper fleetBootstrapper = new FleetBootstrapper();
    private final AirControlAreaBootstrapper airControlAreaBootstrapper = new AirControlAreaBootstrapper();
    private final WeatherDataBootstrapper weatherDataBootstrapper = new WeatherDataBootstrapper();
    private final CustomerCollaboratorBootstrapper customerCollaboratorBootstrapper =
            new CustomerCollaboratorBootstrapper();
    private final FlightRouteBootstrapper flightRouteBootstrapper = new FlightRouteBootstrapper();
    private final Us085DemoBootstrapper us085DemoBootstrapper = new Us085DemoBootstrapper();
    private final RemoteAccessUserBootstrapper remoteAccessUserBootstrapper = new RemoteAccessUserBootstrapper();

    public void execute() {
        registerUser("admin", "Password1", "Admin", "AiControl", "admin@aicontrol.local",
                AiControlRoles.ADMIN, AiControlRoles.BACKOFFICE_OPERATOR);
        registerUser("backoffice", "Password1", "Backoffice", "Operator", "backoffice@aicontrol.local",
                AiControlRoles.BACKOFFICE_OPERATOR);
        engineModelBootstrapper.execute();
        aircraftModelBootstrapper.execute();
        airControlAreaBootstrapper.execute();
        airportBootstrapper.execute();
        airTransportCompanyBootstrapper.execute();
        userBootstrapper.execute();
        customerCollaboratorBootstrapper.execute();
        fleetBootstrapper.execute();
        flightRouteBootstrapper.execute();
        weatherDataBootstrapper.execute();
        us085DemoBootstrapper.execute();
        remoteAccessUserBootstrapper.execute();
    }

    private void registerUser(final String username, final String password, final String firstName,
                              final String lastName, final String email,
                              final eapli.framework.infrastructure.authz.domain.model.Role... roles) {
        if (userRepository.ofIdentity(Username.valueOf(username)).isPresent()) {
            return;
        }

        final var builder = UserBuilderHelper.builder();
        builder.withUsername(username).withPassword(password).withName(firstName, lastName).withEmail(email)
                .withRoles(roles);
        final SystemUser user = builder.build();
        try {
            userRepository.save(user);
        } catch (ConcurrencyException | IntegrityViolationException ignored) {
            // already exists
        }
    }
}
