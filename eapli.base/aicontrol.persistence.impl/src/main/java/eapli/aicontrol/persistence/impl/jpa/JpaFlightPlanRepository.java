package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.FlightPlanWeatherRefDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.ImportedFlightPlanDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.RegisteredFlightPlanDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.ImportedFlightPlanMapper;
import eapli.aicontrol.persistence.impl.jpa.mapper.RegisteredFlightPlanMapper;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class JpaFlightPlanRepository implements FlightPlanRepository {

    private final ImportedFlightPlanDtoJpaRepository importedJpa = new ImportedFlightPlanDtoJpaRepository();
    private final RegisteredFlightPlanDtoJpaRepository registeredJpa = new RegisteredFlightPlanDtoJpaRepository();
    private final FlightPlanWeatherRefDtoJpaRepository weatherRefJpa = new FlightPlanWeatherRefDtoJpaRepository();

    @Override
    public boolean existsByFlightId(final String flightId) {
        return importedJpa.countByFlightId(flightId) > 0;
    }

    @Override
    public ImportedFlightPlan save(final ImportedFlightPlan plan) {
        importedJpa.save(ImportedFlightPlanMapper.toDto(plan));
        return plan;
    }

    @Override
    public Optional<ImportedFlightPlan> findByFlightId(final String flightId) {
        return importedJpa.findByFlightId(flightId).map(ImportedFlightPlanMapper::toDomain);
    }

    @Override
    public Set<String> knownFlightIds() {
        return importedJpa.findAllFlightIdsOrdered();
    }

    @Override
    public boolean existsByFlightDesignator(final String flightDesignator) {
        return registeredJpa.countByFlightDesignator(flightDesignator) > 0;
    }

    @Override
    public FlightPlan saveRegistered(final FlightPlan plan) {
        registeredJpa.save(RegisteredFlightPlanMapper.toDto(plan));
        weatherRefJpa.replaceRefs(plan.flightDesignator(), plan.weatherDataIds());
        return plan;
    }

    @Override
    public boolean existsRegisteredDepartureStrictlyAfter(final String routeName, final LocalDate afterDate) {
        if (routeName == null || routeName.isBlank() || afterDate == null) {
            return false;
        }
        return registeredJpa.existsDepartureStrictlyAfter(routeName.trim().toUpperCase(Locale.ROOT), afterDate);
    }

    @Override
    public boolean existsAssignedToPilotEmail(final String pilotEmail) {
        return registeredJpa.countByPilotEmail(pilotEmail) > 0;
    }

    @Override
    public Optional<FlightPlan> findRegisteredByFlightDesignator(final String flightDesignator) {
        return registeredJpa.findByFlightDesignator(flightDesignator)
                .map(dto -> RegisteredFlightPlanMapper.toDomain(
                        dto, weatherRefJpa.weatherIdsForDesignator(dto.flightDesignator())));
    }

    @Override
    public List<FlightPlan> findAllRegistered() {
        return registeredJpa.findAllOrdered().stream()
                .map(dto -> RegisteredFlightPlanMapper.toDomain(
                        dto, weatherRefJpa.weatherIdsForDesignator(dto.flightDesignator())))
                .toList();
    }

    @Override
    public List<ImportedFlightPlan> findAllImported() {
        return importedJpa.findAllOrdered().stream()
                .map(ImportedFlightPlanMapper::toDomain)
                .toList();
    }

    void deleteImportedForTests() {
        importedJpa.clearAll();
    }

    void deleteRegisteredForTests() {
        weatherRefJpa.clearAll();
        registeredJpa.clearAll();
    }

    private static final class FlightPlanWeatherRefDtoJpaRepository
            extends AiControlJpaRepositoryBase<FlightPlanWeatherRefDTO, FlightPlanWeatherRefDTO, String> {

        FlightPlanWeatherRefDtoJpaRepository() {
            super("flightDesignator");
        }

        List<Long> weatherIdsForDesignator(final String flightDesignator) {
            if (flightDesignator == null || flightDesignator.isBlank()) {
                return List.of();
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT r.weatherDataId FROM FlightPlanWeatherRefDTO r
                            WHERE LOWER(r.flightDesignator) = LOWER(:flightDesignator)
                            ORDER BY r.weatherDataId
                            """,
                    Long.class);
            query.setParameter("flightDesignator", flightDesignator.trim());
            return new ArrayList<>(query.getResultList());
        }

        void replaceRefs(final String flightDesignator, final List<Long> weatherDataIds) {
            if (flightDesignator == null || flightDesignator.isBlank()) {
                return;
            }
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery(
                                """
                                        DELETE FROM FlightPlanWeatherRefDTO r
                                        WHERE LOWER(r.flightDesignator) = LOWER(:flightDesignator)
                                        """)
                        .setParameter("flightDesignator", flightDesignator.trim())
                        .executeUpdate();
                for (final Long weatherId : weatherDataIds) {
                    em.persist(new FlightPlanWeatherRefDTO(flightDesignator.trim(), weatherId));
                }
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM FlightPlanWeatherRefDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }
    }

    private static final class ImportedFlightPlanDtoJpaRepository
            extends AiControlJpaRepositoryBase<ImportedFlightPlanDTO, String, String> {

        ImportedFlightPlanDtoJpaRepository() {
            super("flightId");
        }

        long countByFlightId(final String flightId) {
            if (flightId == null || flightId.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(p) FROM ImportedFlightPlanDTO p WHERE LOWER(p.flightId) = LOWER(:flightId)",
                    Long.class);
            query.setParameter("flightId", flightId.trim());
            return query.getSingleResult();
        }

        Optional<ImportedFlightPlanDTO> findByFlightId(final String flightId) {
            if (flightId == null || flightId.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<ImportedFlightPlanDTO> query = entityManager().createQuery(
                    "SELECT p FROM ImportedFlightPlanDTO p WHERE LOWER(p.flightId) = LOWER(:flightId)",
                    ImportedFlightPlanDTO.class);
            query.setParameter("flightId", flightId.trim());
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        Set<String> findAllFlightIdsOrdered() {
            final TypedQuery<String> query = entityManager().createQuery(
                    "SELECT p.flightId FROM ImportedFlightPlanDTO p ORDER BY p.flightId",
                    String.class);
            return new LinkedHashSet<>(query.getResultList());
        }

        List<ImportedFlightPlanDTO> findAllOrdered() {
            final TypedQuery<ImportedFlightPlanDTO> query = entityManager().createQuery(
                    "SELECT p FROM ImportedFlightPlanDTO p ORDER BY p.flightId",
                    ImportedFlightPlanDTO.class);
            return new ArrayList<>(query.getResultList());
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM ImportedFlightPlanDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }
    }

    private static final class RegisteredFlightPlanDtoJpaRepository
            extends AiControlJpaRepositoryBase<RegisteredFlightPlanDTO, String, String> {

        RegisteredFlightPlanDtoJpaRepository() {
            super("flightDesignator");
        }

        long countByFlightDesignator(final String flightDesignator) {
            if (flightDesignator == null || flightDesignator.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(p) FROM RegisteredFlightPlanDTO p
                            WHERE LOWER(p.flightDesignator) = LOWER(:flightDesignator)
                            """,
                    Long.class);
            query.setParameter("flightDesignator", flightDesignator.trim());
            return query.getSingleResult();
        }

        long countByPilotEmail(final String pilotEmail) {
            if (pilotEmail == null || pilotEmail.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(p) FROM RegisteredFlightPlanDTO p
                            WHERE LOWER(p.pilotEmail) = LOWER(:pilotEmail)
                            """,
                    Long.class);
            query.setParameter("pilotEmail", pilotEmail.trim());
            return query.getSingleResult();
        }

        boolean existsDepartureStrictlyAfter(final String routeName, final LocalDate afterDate) {
            final LocalDateTime threshold = afterDate.plusDays(1).atStartOfDay();
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(p) FROM RegisteredFlightPlanDTO p
                            WHERE UPPER(p.routeName) = :routeName
                            AND p.departureDateTime >= :threshold
                            """,
                    Long.class);
            query.setParameter("routeName", routeName);
            query.setParameter("threshold", threshold);
            return query.getSingleResult() > 0;
        }

        Optional<RegisteredFlightPlanDTO> findByFlightDesignator(final String flightDesignator) {
            if (flightDesignator == null || flightDesignator.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<RegisteredFlightPlanDTO> query = entityManager().createQuery(
                    """
                            SELECT p FROM RegisteredFlightPlanDTO p
                            WHERE LOWER(p.flightDesignator) = LOWER(:flightDesignator)
                            """,
                    RegisteredFlightPlanDTO.class);
            query.setParameter("flightDesignator", flightDesignator.trim());
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        List<RegisteredFlightPlanDTO> findAllOrdered() {
            final TypedQuery<RegisteredFlightPlanDTO> query = entityManager().createQuery(
                    """
                            SELECT p FROM RegisteredFlightPlanDTO p
                            ORDER BY p.flightDesignator
                            """,
                    RegisteredFlightPlanDTO.class);
            return new ArrayList<>(query.getResultList());
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM RegisteredFlightPlanDTO").executeUpdate();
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
