package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.FleetAircraftDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.OperationalFlightDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.FleetAircraftMapper;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JpaFleetAircraftRepository implements FleetAircraftRepository {

    static final String FLIGHT_STATUS_PENDING = "PENDING";

    private final FleetAircraftDtoJpaRepository jpa = new FleetAircraftDtoJpaRepository();
    private final OperationalFlightDtoJpaRepository operationalFlights = new OperationalFlightDtoJpaRepository();

    @Override
    public boolean existsByRegistration(final String registration) {
        return jpa.countByRegistration(registration) > 0;
    }

    @Override
    public FleetAircraft save(final FleetAircraft aircraft) {
        jpa.save(FleetAircraftMapper.toDto(aircraft));
        return aircraft;
    }

    @Override
    public List<FleetAircraft> listByCompany(final String companyName) {
        return jpa.queryWithFilters(companyName, null, null, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndModel(final String companyName, final String modelName) {
        return jpa.queryWithFilters(companyName, modelName, null, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndMaker(final String companyName, final String manufacturerName) {
        return jpa.queryWithFilters(companyName, null, manufacturerName, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndCapacity(final String companyName, final int maxPassengerSeats) {
        return jpa.queryWithFilters(companyName, null, null, maxPassengerSeats);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndAgeYears(final String companyName, final int ageYears) {
        final LocalDate today = LocalDate.now();
        return jpa.queryWithFilters(companyName, null, null, null).stream()
                .filter(a -> a.ageInYearsAt(today) == ageYears)
                .toList();
    }

    @Override
    public Optional<FleetAircraft> findByRegistrationAndCompany(final String registration, final String companyName) {
        return jpa.findByRegistrationAndCompany(registration, companyName);
    }

    @Override
    public boolean hasPendingFlightsFor(final String registration, final String companyName) {
        return operationalFlights.hasPending(registration, companyName);
    }

    void deleteAllForTests() {
        operationalFlights.clearAll();
        jpa.clearAll();
    }

    void insertOperationalFlightForTests(final String registration, final String companyName, final String status) {
        operationalFlights.save(new OperationalFlightDTO(registration, companyName, status));
    }

    private static final class FleetAircraftDtoJpaRepository
            extends AiControlJpaRepositoryBase<FleetAircraftDTO, String, String> {

        FleetAircraftDtoJpaRepository() {
            super("registration");
        }

        long countByRegistration(final String registration) {
            if (registration == null || registration.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(f) FROM FleetAircraftDTO f WHERE LOWER(f.registration) = LOWER(:registration)",
                    Long.class);
            query.setParameter("registration", registration.trim());
            return query.getSingleResult();
        }

        Optional<FleetAircraft> findByRegistrationAndCompany(final String registration, final String companyName) {
            final StringBuilder jpql = new StringBuilder(baseJoinSelect());
            jpql.append("""
                    AND LOWER(f.registration) = LOWER(:registration)
                    AND LOWER(f.companyName) = LOWER(:companyName)
                    """);
            final TypedQuery<Object[]> query = entityManager().createQuery(jpql.toString(), Object[].class);
            query.setParameter("registration", registration.trim());
            query.setParameter("companyName", companyName.trim());
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst().map(this::mapRow);
        }

        List<FleetAircraft> queryWithFilters(final String companyName, final String modelName,
                                           final String manufacturerName, final Integer capacity) {
            final StringBuilder jpql = new StringBuilder(baseJoinSelect());
            jpql.append(" AND LOWER(f.companyName) = LOWER(:companyName)");
            if (modelName != null) {
                jpql.append(" AND LOWER(f.modelName) = LOWER(:modelName)");
            }
            if (manufacturerName != null) {
                jpql.append(" AND LOWER(f.manufacturerName) = LOWER(:manufacturerName)");
            }
            if (capacity != null) {
                jpql.append(" AND m.maxPassengerSeats = :capacity");
            }
            jpql.append(" ORDER BY f.registration");

            final TypedQuery<Object[]> query = entityManager().createQuery(jpql.toString(), Object[].class);
            query.setParameter("companyName", companyName.trim());
            if (modelName != null) {
                query.setParameter("modelName", modelName.trim());
            }
            if (manufacturerName != null) {
                query.setParameter("manufacturerName", manufacturerName.trim());
            }
            if (capacity != null) {
                query.setParameter("capacity", capacity);
            }

            final List<FleetAircraft> result = new ArrayList<>();
            for (final Object[] row : query.getResultList()) {
                result.add(mapRow(row));
            }
            return result;
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM FleetAircraftDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }

        private static String baseJoinSelect() {
            return """
                    SELECT f, m.maxPassengerSeats FROM FleetAircraftDTO f, AircraftModelDTO m
                    WHERE LOWER(f.modelName) = LOWER(m.id.modelName)
                      AND LOWER(f.manufacturerName) = LOWER(m.id.manufacturerName)
                    """;
        }

        private FleetAircraft mapRow(final Object[] row) {
            return FleetAircraftMapper.toDomain((FleetAircraftDTO) row[0], (Integer) row[1]);
        }
    }

    private static final class OperationalFlightDtoJpaRepository
            extends AiControlJpaRepositoryBase<OperationalFlightDTO, Long, Long> {

        OperationalFlightDtoJpaRepository() {
            super("id");
        }

        boolean hasPending(final String registration, final String companyName) {
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(o) FROM OperationalFlightDTO o
                            WHERE LOWER(o.registration) = LOWER(:registration)
                              AND LOWER(o.companyName) = LOWER(:companyName)
                              AND o.status = :status
                            """,
                    Long.class);
            query.setParameter("registration", registration.trim());
            query.setParameter("companyName", companyName.trim());
            query.setParameter("status", FLIGHT_STATUS_PENDING);
            return query.getSingleResult() > 0;
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM OperationalFlightDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }
    }
}
