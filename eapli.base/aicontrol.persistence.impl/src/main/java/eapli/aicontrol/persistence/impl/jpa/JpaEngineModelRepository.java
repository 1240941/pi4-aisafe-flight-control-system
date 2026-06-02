package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.EngineModelDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.EngineModelIdDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.EngineModelMapper;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JpaEngineModelRepository implements EngineModelRepository {

    private final EngineModelDtoJpaRepository jpa = new EngineModelDtoJpaRepository();

    @Override
    public Optional<EngineModel> findByNameAndManufacturer(final String name, final String manufacturerName) {
        return jpa.findByNameAndManufacturer(name, manufacturerName).map(EngineModelMapper::toDomain);
    }

    @Override
    public boolean existsByNameAndManufacturer(final String name, final String manufacturerName) {
        return jpa.countByNameAndManufacturer(name, manufacturerName) > 0;
    }

    @Override
    public EngineModel save(final EngineModel engineModel) {
        return EngineModelMapper.toDomain(jpa.save(EngineModelMapper.toDto(engineModel)));
    }

    @Override
    public Iterable<EngineModel> findAll() {
        final List<EngineModel> result = new ArrayList<>();
        for (final EngineModelDTO dto : jpa.findAll()) {
            result.add(EngineModelMapper.toDomain(dto));
        }
        return result;
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class EngineModelDtoJpaRepository
            extends AiControlJpaRepositoryBase<EngineModelDTO, EngineModelIdDTO, EngineModelIdDTO> {

        EngineModelDtoJpaRepository() {
            super("id");
        }

        long countByNameAndManufacturer(final String name, final String manufacturerName) {
            if (name == null || name.isBlank() || manufacturerName == null || manufacturerName.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(e) FROM EngineModelDTO e
                            WHERE LOWER(e.id.modelName) = LOWER(:name)
                              AND LOWER(e.id.manufacturerName) = LOWER(:manufacturer)
                            """,
                    Long.class);
            query.setParameter("name", name.trim());
            query.setParameter("manufacturer", manufacturerName.trim());
            return query.getSingleResult();
        }

        Optional<EngineModelDTO> findByNameAndManufacturer(final String name, final String manufacturerName) {
            if (name == null || name.isBlank() || manufacturerName == null || manufacturerName.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<EngineModelDTO> query = entityManager().createQuery(
                    """
                            SELECT e FROM EngineModelDTO e
                            WHERE LOWER(e.id.modelName) = LOWER(:name)
                              AND LOWER(e.id.manufacturerName) = LOWER(:manufacturer)
                            """,
                    EngineModelDTO.class);
            query.setParameter("name", name.trim());
            query.setParameter("manufacturer", manufacturerName.trim());
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM EngineModelDTO").executeUpdate();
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
