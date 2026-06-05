package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.persistence.impl.jpa.dto.PilotDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.PilotMapper;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class JpaPilotRepository implements PilotRepository {

    private final PilotDtoJpaRepository jpa = new PilotDtoJpaRepository();

    @Override
    public Pilot save(final Pilot pilot) {
        return PilotMapper.toDomain(jpa.save(PilotMapper.toDto(pilot)));
    }

    @Override
    public List<Pilot> findByCompanyName(final String companyName) {
        return jpa.findByCompanyName(companyName).stream().map(PilotMapper::toDomain).toList();
    }

    @Override
    public boolean existsByEmail(final UserEmail email) {
        return jpa.countByEmail(email.address()) > 0;
    }

    @Override
    public Optional<Pilot> findByEmail(final UserEmail email) {
        return jpa.findByEmail(email.address()).map(PilotMapper::toDomain);
    }

    @Override
    public Pilot update(final Pilot pilot) {
        return save(pilot);
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class PilotDtoJpaRepository extends AiControlJpaRepositoryBase<PilotDTO, String, String> {

        PilotDtoJpaRepository() {
            super("email");
        }

        long countByEmail(final String email) {
            if (email == null || email.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(p) FROM PilotDTO p WHERE LOWER(p.email) = LOWER(:email)",
                    Long.class);
            query.setParameter("email", email.trim());
            return query.getSingleResult();
        }

        Optional<PilotDTO> findByEmail(final String email) {
            if (email == null || email.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<PilotDTO> query = entityManager().createQuery(
                    "SELECT p FROM PilotDTO p WHERE LOWER(p.email) = LOWER(:email)",
                    PilotDTO.class);
            query.setParameter("email", email.trim());
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        List<PilotDTO> findByCompanyName(final String companyName) {
            final TypedQuery<PilotDTO> query = entityManager().createQuery(
                    """
                            SELECT p FROM PilotDTO p
                            WHERE LOWER(p.companyName) = LOWER(:companyName)
                            ORDER BY p.email
                            """,
                    PilotDTO.class);
            query.setParameter("companyName", companyName == null ? "" : companyName.trim());
            return query.getResultList();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM PilotDTO").executeUpdate();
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
