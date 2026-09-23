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
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;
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
        return new JpaAircraftModelRepository();
    }

    public AirportRepository airports() {
        return new JpaAirportRepository();
    }

    public AirControlAreaRepository airControlAreas() {
        return new JpaAirControlAreaRepository();
    }

    public EngineModelRepository engineModels() {
        return new JpaEngineModelRepository();
    }

    public CustomerCollaboratorRepository customerCollaborators() {
        return new JpaCustomerCollaboratorRepository();
    }

    public DomainUserRepository domainUsers() {
        return new JpaDomainUserRepository();
    }

    public AirTransportCompanyRepository airTransportCompanies() {
        return new JpaAirTransportCompanyRepository();
    }

    public PilotRepository pilots() {
        return new JpaPilotRepository();
    }

    public FleetAircraftRepository fleetAircraft() {
        return new JpaFleetAircraftRepository();
    }

    public WeatherDataRepository weatherData() {
        return new JpaWeatherDataRepository();
    }

    public FlightPlanRepository flightPlans() {
        return new JpaFlightPlanRepository();
    }

    /**
     * Flight routes between airports (US073). JPA DTO implementation.
     */
    public FlightRouteRepository flightRoutes() {
        return new JpaFlightRouteRepository();
    }

    public MonthlyStatisticsRepository monthlyStatistics() {
        return new JpaMonthlyStatisticsRepository();
    }
}