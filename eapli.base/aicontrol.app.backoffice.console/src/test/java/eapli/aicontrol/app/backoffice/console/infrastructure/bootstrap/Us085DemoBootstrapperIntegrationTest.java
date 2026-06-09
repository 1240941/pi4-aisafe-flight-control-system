package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.airportmanagement.application.AirportRepositoryProvider;
import eapli.aicontrol.flightplanmanagement.application.FlightPlanRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class Us085DemoBootstrapperIntegrationTest {

    @BeforeEach
    void setUp() {
        AuthzRegistry.configure(PersistenceContext.repositories().users(), new AiControlPasswordPolicy(),
                new PlainTextEncoder());
    }

    @Test
    void fullBootstrapSeedsRegisteredAndImportedDemoPlan() {
        new AiControlBootstrapper().execute();

        assertTrue(FlightRouteRepositoryProvider.get().findByRouteName("AI101").isPresent(),
                "bootstrap flight route AI101 missing");
        assertTrue(AirportRepositoryProvider.get().existsByIataCode("VSE"),
                "bootstrap airport VSE missing");
        final var plans = FlightPlanRepositoryProvider.get();
        assertTrue(plans.findByFlightId(Us085DemoBootstrapper.DEMO_DESIGNATOR).isPresent(),
                "imported DSL plan missing");
        assertTrue(plans.findRegisteredByFlightDesignator(Us085DemoBootstrapper.DEMO_DESIGNATOR).isPresent(),
                "registered plan missing");
        assertTrue(DomainUserRepositoryProvider.get()
                .findPilotByEmail(Us085DemoBootstrapper.DEMO_PILOT_EMAIL).isPresent(),
                "demo pilot missing");
    }

}
