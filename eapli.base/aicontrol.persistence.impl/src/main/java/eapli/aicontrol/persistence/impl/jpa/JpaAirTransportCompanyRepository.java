package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.AirTransportCompanyDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.AirTransportCompanyMapper;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JpaAirTransportCompanyRepository implements AirTransportCompanyRepository {

    private final AirTransportCompanyDtoJpaRepository jpa = new AirTransportCompanyDtoJpaRepository();

    @Override
    public boolean existsByCompanyName(final String companyName) {
        return jpa.countByCompanyName(companyName) > 0;
    }

    @Override
    public AirTransportCompany save(final AirTransportCompany company) {
        return AirTransportCompanyMapper.toDomain(jpa.save(AirTransportCompanyMapper.toDto(company)));
    }

    @Override
    public Optional<AirTransportCompany> findByCompanyName(final String companyName) {
        return jpa.findByCompanyName(companyName).map(AirTransportCompanyMapper::toDomain);
    }

    @Override
    public Iterable<AirTransportCompany> findAll() {
        final List<AirTransportCompany> result = new ArrayList<>();
        for (final AirTransportCompanyDTO dto : jpa.findAll()) {
            result.add(AirTransportCompanyMapper.toDomain(dto));
        }
        return result;
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class AirTransportCompanyDtoJpaRepository
            extends AiControlJpaRepositoryBase<AirTransportCompanyDTO, String, String> {

        AirTransportCompanyDtoJpaRepository() {
            super("companyName");
        }

        long countByCompanyName(final String companyName) {
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(c) FROM AirTransportCompanyDTO c WHERE LOWER(c.companyName) = LOWER(:companyName)",
                    Long.class);
            query.setParameter("companyName", normalizeCompanyName(companyName));
            return query.getSingleResult();
        }

        Optional<AirTransportCompanyDTO> findByCompanyName(final String companyName) {
            if (companyName == null || companyName.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<AirTransportCompanyDTO> query = entityManager().createQuery(
                    "SELECT c FROM AirTransportCompanyDTO c WHERE LOWER(c.companyName) = LOWER(:companyName)",
                    AirTransportCompanyDTO.class);
            query.setParameter("companyName", normalizeCompanyName(companyName));
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM AirTransportCompanyDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }

        private static String normalizeCompanyName(final String companyName) {
            return companyName.trim().toUpperCase(Locale.ROOT);
        }
    }
}
