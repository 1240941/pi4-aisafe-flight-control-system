package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.persistence.impl.h2.H2FlightPlanRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.ImportedFlightPlanDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.ImportedFlightPlanMapper;
import jakarta.persistence.TypedQuery;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Imported plans via JPA; registered plans still on H2 until US080 persistence migration.
 */
public class JpaFlightPlanRepository implements FlightPlanRepository {

    private final ImportedFlightPlanDtoJpaRepository importedJpa = new ImportedFlightPlanDtoJpaRepository();
    private final H2FlightPlanRepository registeredDelegate = new H2FlightPlanRepository();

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
        return registeredDelegate.existsByFlightDesignator(flightDesignator);
    }

    @Override
    public FlightPlan saveRegistered(final FlightPlan plan) {
        return registeredDelegate.saveRegistered(plan);
    }

    void deleteImportedForTests() {
        importedJpa.clearAll();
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
}
