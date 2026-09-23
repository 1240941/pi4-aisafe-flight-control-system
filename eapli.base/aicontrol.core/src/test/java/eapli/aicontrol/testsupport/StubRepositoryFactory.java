package eapli.aicontrol.testsupport;

import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.infrastructure.persistence.RepositoryFactory;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

public final class StubRepositoryFactory implements RepositoryFactory {

    private final FlightRouteRepository flightRoutes;
    private final FlightPlanRepository flightPlans;
    private final DomainUserRepository domainUsers;
    private final AirportRepository airports;

    public StubRepositoryFactory(final FlightRouteRepository flightRoutes,
                                 final FlightPlanRepository flightPlans,
                                 final DomainUserRepository domainUsers,
                                 final AirportRepository airports) {
        this.flightRoutes = flightRoutes;
        this.flightPlans = flightPlans;
        this.domainUsers = domainUsers;
        this.airports = airports;
    }

    @Override
    public TransactionalContext newTransactionalContext() {
        return null;
    }

    @Override
    public UserRepository users(final TransactionalContext autoTx) {
        throw new UnsupportedOperationException();
    }

    @Override
    public UserRepository users() {
        throw new UnsupportedOperationException();
    }

    public FlightRouteRepository flightRoutes() {
        return flightRoutes;
    }

    public FlightPlanRepository flightPlans() {
        return flightPlans;
    }

    public DomainUserRepository domainUsers() {
        return domainUsers;
    }

    public AirportRepository airports() {
        return airports;
    }
}
