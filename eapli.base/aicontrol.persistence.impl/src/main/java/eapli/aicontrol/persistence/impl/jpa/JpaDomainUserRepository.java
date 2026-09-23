package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.persistence.impl.jpa.dto.DomainUserDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.DomainUserMapper;
import eapli.aicontrol.usermanagement.domain.DomainClock;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import jakarta.persistence.TypedQuery;

import java.util.Optional;

public class JpaDomainUserRepository implements DomainUserRepository {

    private final DomainUserDtoJpaRepository jpa = new DomainUserDtoJpaRepository();

    @Override
    public User save(final User user) {
        jpa.save(DomainUserMapper.toDto(user));
        return user;
    }

    @Override
    public boolean existsByEmail(final UserEmail email) {
        return jpa.countByEmail(email.address()) > 0;
    }

    @Override
    public Optional<String> airTransportCompanyNameForUserEmail(final String email) {
        return jpa.findByEmail(email).flatMap(DomainUserMapper::airTransportCompanyName);
    }

    @Override
    public Optional<Pilot> findPilotByEmail(final String email) {
        return jpa.findByEmail(email).flatMap(DomainUserMapper::toPilot);
    }

    @Override
    public boolean hasValidSecurityClearanceForUserEmail(final String email) {
        return jpa.findByEmail(email)
                .map(dto -> dto.securityExpiry() != null
                        && dto.securityExpiry().isAfter(DomainClock.today()))
                .orElse(false);
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class DomainUserDtoJpaRepository
            extends AiControlJpaRepositoryBase<DomainUserDTO, String, String> {

        DomainUserDtoJpaRepository() {
            super("email");
        }

        long countByEmail(final String email) {
            if (email == null || email.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(u) FROM DomainUserDTO u WHERE LOWER(u.email) = LOWER(:email)",
                    Long.class);
            query.setParameter("email", email.trim());
            return query.getSingleResult();
        }

        Optional<DomainUserDTO> findByEmail(final String email) {
            if (email == null || email.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<DomainUserDTO> query = entityManager().createQuery(
                    "SELECT u FROM DomainUserDTO u WHERE LOWER(u.email) = LOWER(:email)",
                    DomainUserDTO.class);
            query.setParameter("email", email.trim());
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM DomainUserDTO").executeUpdate();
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
