package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.CustomerCollaboratorDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.CustomerCollaboratorIdDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.CustomerCollaboratorMapper;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class JpaCustomerCollaboratorRepository implements CustomerCollaboratorRepository {

    private final CustomerCollaboratorDtoJpaRepository jpa = new CustomerCollaboratorDtoJpaRepository();

    @Override
    public boolean existsByEmailAndCustomer(final String email, final CustomerType customerType,
                                            final String customerRef) {
        return jpa.countByEmailAndCustomer(email, customerType, customerRef) > 0;
    }

    @Override
    public CustomerCollaborator save(final CustomerCollaborator collaborator) {
        return CustomerCollaboratorMapper.toDomain(jpa.save(CustomerCollaboratorMapper.toDto(collaborator)));
    }

    @Override
    public void deleteByEmailAndCustomer(final String email, final CustomerType customerType, final String customerRef) {
        jpa.deleteByEmailAndCustomer(email, customerType, customerRef);
    }

    @Override
    public List<CustomerCollaborator> findByCustomer(final CustomerType customerType, final String customerRef) {
        return jpa.findByCustomer(customerType, customerRef).stream()
                .map(CustomerCollaboratorMapper::toDomain)
                .toList();
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class CustomerCollaboratorDtoJpaRepository
            extends AiControlJpaRepositoryBase<CustomerCollaboratorDTO, CustomerCollaboratorIdDTO, CustomerCollaboratorIdDTO> {

        CustomerCollaboratorDtoJpaRepository() {
            super("id");
        }

        long countByEmailAndCustomer(final String email, final CustomerType customerType, final String customerRef) {
            if (email == null || email.isBlank() || customerRef == null || customerRef.isBlank()) {
                return 0;
            }
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(c) FROM CustomerCollaboratorDTO c
                            WHERE LOWER(c.id.userEmail) = LOWER(:email)
                              AND c.id.customerType = :customerType
                              AND LOWER(c.id.customerRef) = LOWER(:customerRef)
                            """,
                    Long.class);
            query.setParameter("email", email.trim());
            query.setParameter("customerType", customerType);
            query.setParameter("customerRef", customerRef.trim());
            return query.getSingleResult();
        }

        void deleteByEmailAndCustomer(final String email, final CustomerType customerType, final String customerRef) {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery(
                                """
                                        DELETE FROM CustomerCollaboratorDTO c
                                        WHERE LOWER(c.id.userEmail) = LOWER(:email)
                                          AND c.id.customerType = :customerType
                                          AND LOWER(c.id.customerRef) = LOWER(:customerRef)
                                        """)
                        .setParameter("email", email.trim())
                        .setParameter("customerType", customerType)
                        .setParameter("customerRef", customerRef.trim())
                        .executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }

        List<CustomerCollaboratorDTO> findByCustomer(final CustomerType customerType, final String customerRef) {
            final TypedQuery<CustomerCollaboratorDTO> query = entityManager().createQuery(
                    """
                            SELECT c FROM CustomerCollaboratorDTO c
                            WHERE c.id.customerType = :customerType
                              AND LOWER(c.id.customerRef) = LOWER(:customerRef)
                            ORDER BY c.id.userEmail
                            """,
                    CustomerCollaboratorDTO.class);
            query.setParameter("customerType", customerType);
            query.setParameter("customerRef", customerRef == null ? "" : customerRef.trim());
            return query.getResultList();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM CustomerCollaboratorDTO").executeUpdate();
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
