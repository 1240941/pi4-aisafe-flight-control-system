package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.AircraftModelDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.AircraftModelIdDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.AircraftModelMapper;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class JpaAircraftModelRepository implements AircraftModelRepository {

    private final AircraftModelDtoJpaRepository jpa = new AircraftModelDtoJpaRepository();

    @Override
    public Optional<AircraftModel> ofIdentity(final String modelName) {
        if (modelName == null || modelName.isBlank()) {
            return Optional.empty();
        }
        final List<AircraftModelDTO> matches = jpa.findAllByModelName(modelName);
        if (matches.isEmpty()) {
            return Optional.empty();
        }
        if (matches.size() > 1) {
            throw new IllegalStateException(
                    "Multiple aircraft models share the same name; use findByNameAndManufacturer");
        }
        return Optional.of(AircraftModelMapper.toDomain(matches.getFirst()));
    }

    @Override
    public Optional<AircraftModel> findByNameAndManufacturer(final String modelName, final String manufacturerName) {
        return jpa.findByNameAndManufacturer(modelName, manufacturerName).map(AircraftModelMapper::toDomain);
    }

    @Override
    public AircraftModel save(final AircraftModel aircraftModel) {
        return AircraftModelMapper.toDomain(jpa.save(AircraftModelMapper.toDto(aircraftModel)));
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class AircraftModelDtoJpaRepository
            extends AiControlJpaRepositoryBase<AircraftModelDTO, AircraftModelIdDTO, AircraftModelIdDTO> {

        AircraftModelDtoJpaRepository() {
            super("id");
        }

        List<AircraftModelDTO> findAllByModelName(final String modelName) {
            final TypedQuery<AircraftModelDTO> query = entityManager().createQuery(
                    "SELECT a FROM AircraftModelDTO a WHERE LOWER(a.id.modelName) = LOWER(:modelName)",
                    AircraftModelDTO.class);
            query.setParameter("modelName", modelName.trim());
            return query.getResultList();
        }

        Optional<AircraftModelDTO> findByNameAndManufacturer(final String modelName, final String manufacturerName) {
            if (modelName == null || modelName.isBlank() || manufacturerName == null || manufacturerName.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<AircraftModelDTO> query = entityManager().createQuery(
                    """
                            SELECT a FROM AircraftModelDTO a
                            WHERE LOWER(a.id.modelName) = LOWER(:modelName)
                              AND LOWER(a.id.manufacturerName) = LOWER(:manufacturer)
                            """,
                    AircraftModelDTO.class);
            query.setParameter("modelName", modelName.trim());
            query.setParameter("manufacturer", manufacturerName.trim());
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM AircraftModelDTO").executeUpdate();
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
