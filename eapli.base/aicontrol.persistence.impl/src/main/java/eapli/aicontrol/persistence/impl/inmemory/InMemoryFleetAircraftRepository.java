package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryFleetAircraftRepository implements FleetAircraftRepository {

    static final String FLIGHT_STATUS_PENDING = "PENDING";

    private final AircraftModelRepository aircraftModels;
    private final Map<String, FleetAircraft> aircraftByRegistration = new LinkedHashMap<>();
    private final List<OperationalFlightRecord> operationalFlights = new ArrayList<>();

    public InMemoryFleetAircraftRepository(final AircraftModelRepository aircraftModels) {
        this.aircraftModels = aircraftModels;
    }

    @Override
    public boolean existsByRegistration(final String registration) {
        return aircraftByRegistration.containsKey(normalizeRegistration(registration));
    }

    @Override
    public FleetAircraft save(final FleetAircraft aircraft) {
        aircraftByRegistration.put(normalizeRegistration(aircraft.registration()), aircraft);
        return aircraft;
    }

    @Override
    public List<FleetAircraft> listByCompany(final String companyName) {
        return queryWithFilters(companyName, null, null, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndModel(final String companyName, final String modelName) {
        return queryWithFilters(companyName, modelName, null, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndMaker(final String companyName, final String manufacturerName) {
        return queryWithFilters(companyName, null, manufacturerName, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndCapacity(final String companyName, final int maxPassengerSeats) {
        return queryWithFilters(companyName, null, null, maxPassengerSeats);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndAgeYears(final String companyName, final int ageYears) {
        final LocalDate today = LocalDate.now();
        return queryWithFilters(companyName, null, null, null).stream()
                .filter(a -> a.ageInYearsAt(today) == ageYears)
                .toList();
    }

    @Override
    public Optional<FleetAircraft> findByRegistrationAndCompany(final String registration, final String companyName) {
        final FleetAircraft stored = aircraftByRegistration.get(normalizeRegistration(registration));
        if (stored == null || !stored.companyName().equalsIgnoreCase(companyName.trim())) {
            return Optional.empty();
        }
        return enrichFromAircraftModel(stored);
    }

    @Override
    public boolean hasPendingFlightsFor(final String registration, final String companyName) {
        final String reg = normalizeRegistration(registration);
        final String company = companyName.trim().toLowerCase(Locale.ROOT);
        return operationalFlights.stream()
                .anyMatch(f -> f.registration.equals(reg)
                        && f.companyName.equals(company)
                        && FLIGHT_STATUS_PENDING.equals(f.status));
    }

    void insertOperationalFlightForTests(final String registration, final String companyName, final String status) {
        operationalFlights.add(new OperationalFlightRecord(
                normalizeRegistration(registration),
                companyName.trim().toLowerCase(Locale.ROOT),
                status));
    }

    private List<FleetAircraft> queryWithFilters(final String companyName, final String modelName,
                                                 final String manufacturerName, final Integer capacity) {
        final String normalizedCompany = companyName.trim().toLowerCase(Locale.ROOT);
        final List<FleetAircraft> result = new ArrayList<>();
        for (final FleetAircraft stored : aircraftByRegistration.values()) {
            if (!stored.companyName().toLowerCase(Locale.ROOT).equals(normalizedCompany)) {
                continue;
            }
            if (modelName != null && !stored.modelName().equalsIgnoreCase(modelName.trim())) {
                continue;
            }
            if (manufacturerName != null && !stored.manufacturerName().equalsIgnoreCase(manufacturerName.trim())) {
                continue;
            }
            final Optional<FleetAircraft> enriched = enrichFromAircraftModel(stored);
            if (enriched.isEmpty()) {
                continue;
            }
            if (capacity != null && enriched.get().maxPassengerSeats() != capacity) {
                continue;
            }
            result.add(enriched.get());
        }
        result.sort(Comparator.comparing(FleetAircraft::registration, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    private Optional<FleetAircraft> enrichFromAircraftModel(final FleetAircraft stored) {
        return aircraftModels.findByNameAndManufacturer(stored.modelName(), stored.manufacturerName())
                .map(model -> new FleetAircraft(
                        stored.registration(),
                        stored.companyName(),
                        stored.modelName(),
                        stored.manufacturerName(),
                        model.maxPassengerSeats(),
                        stored.manufactureDate(),
                        stored.operationalStatus(),
                        stored.countryIsoCode(),
                        stored.engineModelName(),
                        stored.engineManufacturerName(),
                        stored.economySeats(),
                        stored.businessSeats(),
                        stored.firstSeats()));
    }

    private static String normalizeRegistration(final String registration) {
        return registration.trim().toLowerCase(Locale.ROOT);
    }

    private record OperationalFlightRecord(String registration, String companyName, String status) {
    }
}
