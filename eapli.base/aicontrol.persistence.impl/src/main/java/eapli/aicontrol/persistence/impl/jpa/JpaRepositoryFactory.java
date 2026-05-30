package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.Application;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.infrastructure.persistence.RepositoryFactory;
import eapli.aicontrol.persistence.impl.h2.H2AircraftModelRepository;
import eapli.aicontrol.persistence.impl.h2.H2AirControlAreaRepository;
import eapli.aicontrol.persistence.impl.h2.H2AirportRepository;
import eapli.aicontrol.persistence.impl.h2.H2AirTransportCompanyRepository;
import eapli.aicontrol.persistence.impl.h2.H2CustomerCollaboratorRepository;
import eapli.aicontrol.persistence.impl.h2.H2DomainUserRepository;
import eapli.aicontrol.persistence.impl.h2.H2EngineModelRepository;
import eapli.aicontrol.persistence.impl.h2.H2FleetAircraftRepository;
import eapli.aicontrol.persistence.impl.h2.H2FlightPlanRepository;
import eapli.aicontrol.persistence.impl.h2.H2FlightRouteRepository;
import eapli.aicontrol.persistence.impl.h2.H2WeatherDataRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.jpa.JpaAutoTxUserRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

public class JpaRepositoryFactory implements RepositoryFactory {
    @Override
    public UserRepository users(final TransactionalContext autoTx) {
        return new JpaAutoTxUserRepository(autoTx);
    }

    @Override
    public UserRepository users() {
        return new JpaAutoTxUserRepository(Application.settings().getPersistenceUnitName(),
                Application.settings().getExtendedPersistenceProperties());
    }

    @Override
    public TransactionalContext newTransactionalContext() {
        return JpaAutoTxRepository.buildTransactionalContext(Application.settings().getPersistenceUnitName(),
                Application.settings().getExtendedPersistenceProperties());
    }

    public AircraftModelRepository aircraftModels() {
        return new H2AircraftModelRepository();
    }

    public AirportRepository airports() {
        return new H2AirportRepository();
    }

    public AirControlAreaRepository airControlAreas() {
        return new H2AirControlAreaRepository();
    }

    public EngineModelRepository engineModels() {
        return new H2EngineModelRepository();
    }

    public CustomerCollaboratorRepository customerCollaborators() {
        return new H2CustomerCollaboratorRepository();
    }

    public DomainUserRepository domainUsers() {
        return new H2DomainUserRepository();
    }

    public AirTransportCompanyRepository airTransportCompanies() {
        return new H2AirTransportCompanyRepository();
    }

    public FleetAircraftRepository fleetAircraft() {
        return new H2FleetAircraftRepository();
    }

    /**
     * Weather observations for air control areas (US041). JDBC/H2 implementation, same DB URL as other H2 repos.
     */
    public WeatherDataRepository weatherData() {
        return new H2WeatherDataRepository();
    }

    /**
     * Imported flight plans (US121). JDBC/H2 implementation, same DB URL as other H2 repos.
     */
    public FlightPlanRepository flightPlans() {
        return new H2FlightPlanRepository();
    }

    /**
     * Flight routes between airports (US073). JDBC/H2 implementation, same DB URL as other H2 repos.
     */
    public FlightRouteRepository flightRoutes() {
        return new H2FlightRouteRepository();
    }
}