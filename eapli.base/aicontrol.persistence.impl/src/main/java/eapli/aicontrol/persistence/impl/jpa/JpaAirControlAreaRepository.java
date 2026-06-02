package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.AirControlAreaDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.AirControlAreaMapper;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JpaAirControlAreaRepository implements AirControlAreaRepository {

    private final AirControlAreaDtoJpaRepository jpa = new AirControlAreaDtoJpaRepository();

    @Override
    public boolean existsByAreaCode(final String areaCode) {
        return jpa.countByAreaCode(areaCode) > 0;
    }

    @Override
    public AirControlArea save(final AirControlArea airControlArea) {
        return AirControlAreaMapper.toDomain(jpa.save(AirControlAreaMapper.toDto(airControlArea)));
    }

    @Override
    public Iterable<AirControlArea> findAll() {
        final List<AirControlArea> result = new ArrayList<>();
        for (final AirControlAreaDTO dto : jpa.findAll()) {
            result.add(AirControlAreaMapper.toDomain(dto));
        }
        return result;
    }

    @Override
    public Optional<AirControlArea> findByAreaCode(final String areaCode) {
        return jpa.findByAreaCode(areaCode).map(AirControlAreaMapper::toDomain);
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class AirControlAreaDtoJpaRepository
            extends AiControlJpaRepositoryBase<AirControlAreaDTO, String, String> {

        AirControlAreaDtoJpaRepository() {
            super("areaCode");
        }

        long countByAreaCode(final String areaCode) {
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(a) FROM AirControlAreaDTO a WHERE LOWER(a.areaCode) = LOWER(:areaCode)",
                    Long.class);
            query.setParameter("areaCode", normalizeAreaCode(areaCode));
            return query.getSingleResult();
        }

        Optional<AirControlAreaDTO> findByAreaCode(final String areaCode) {
            if (areaCode == null || areaCode.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<AirControlAreaDTO> query = entityManager().createQuery(
                    "SELECT a FROM AirControlAreaDTO a WHERE LOWER(a.areaCode) = LOWER(:areaCode)",
                    AirControlAreaDTO.class);
            query.setParameter("areaCode", normalizeAreaCode(areaCode));
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM AirControlAreaDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }

        private static String normalizeAreaCode(final String areaCode) {
            return areaCode.trim().toUpperCase(Locale.ROOT);
        }
    }
}
