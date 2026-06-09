package eapli.aicontrol.persistence.impl.inmemory;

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
import eapli.framework.infrastructure.authz.repositories.impl.inmemory.InMemoryUserRepository;

/**
 * Dev factory: domain aggregates in Java collections; auth users in memory.
 */
public class InMemoryRepositoryFactory implements RepositoryFactory {

    private final UserRepository users = new InMemoryUserRepository();
    private final AirportRepository airports = new InMemoryAirportRepository();
    private final AirControlAreaRepository airControlAreas = new InMemoryAirControlAreaRepository();
    private final AirTransportCompanyRepository airTransportCompanies = new InMemoryAirTransportCompanyRepository();
    private final FlightRouteRepository flightRoutes = new InMemoryFlightRouteRepository();
    private final EngineModelRepository engineModels = new InMemoryEngineModelRepository();
    private final AircraftModelRepository aircraftModels = new InMemoryAircraftModelRepository();
    private final FleetAircraftRepository fleetAircraft = new InMemoryFleetAircraftRepository(aircraftModels);
    private final CustomerCollaboratorRepository customerCollaborators = new InMemoryCustomerCollaboratorRepository();
    private final DomainUserRepository domainUsers = new InMemoryDomainUserRepository();
    private final PilotRepository pilots = new InMemoryPilotRepository();
    private final WeatherDataRepository weatherData = new InMemoryWeatherDataRepository();
    private final InMemoryFlightPlanRepository flightPlans = new InMemoryFlightPlanRepository();
    private final InMemoryMonthlyStatisticsRepository monthlyStatistics =
            new InMemoryMonthlyStatisticsRepository(
                    flightPlans,
                    (InMemoryPilotRepository) pilots,
                    (InMemoryFlightRouteRepository) flightRoutes,
                    (InMemoryAirportRepository) airports);

    @Override
    public UserRepository users(final TransactionalContext tx) {
        return users;
    }

    @Override
    public UserRepository users() {
        return users;
    }

    @Override
    public TransactionalContext newTransactionalContext() {
        return null;
    }

    public AirportRepository airports() {
        return airports;
    }

    public AircraftModelRepository aircraftModels() {
        return aircraftModels;
    }

    public AirControlAreaRepository airControlAreas() {
        return airControlAreas;
    }

    public EngineModelRepository engineModels() {
        return engineModels;
    }

    public CustomerCollaboratorRepository customerCollaborators() {
        return customerCollaborators;
    }

    public DomainUserRepository domainUsers() {
        return domainUsers;
    }

    public AirTransportCompanyRepository airTransportCompanies() {
        return airTransportCompanies;
    }

    public PilotRepository pilots() {
        return pilots;
    }

    public FleetAircraftRepository fleetAircraft() {
        return fleetAircraft;
    }

    public WeatherDataRepository weatherData() {
        return weatherData;
    }

    public FlightPlanRepository flightPlans() {
        return flightPlans;
    }

    public FlightRouteRepository flightRoutes() {
        return flightRoutes;
    }

    public MonthlyStatisticsRepository monthlyStatistics() {
        return monthlyStatistics;
    }
}
