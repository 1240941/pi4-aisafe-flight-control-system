package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.Application;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaTransactionalRepository;

/**
 * Shared JPA base for persistence DTOs (remote PostgreSQL / in-memory H2 via {@link Application#settings()}).
 */
/* package */ abstract class AiControlJpaRepositoryBase<T, K, I> extends JpaTransactionalRepository<T, K, I> {

    AiControlJpaRepositoryBase(final String identityFieldName) {
        super(Application.settings().getPersistenceUnitName(),
                Application.settings().getExtendedPersistenceProperties(),
                identityFieldName);
    }
}
