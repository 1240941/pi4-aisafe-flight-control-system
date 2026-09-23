package eapli.aicontrol.usermanagement.repositories;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public class DomainUserRepositoryProvider {
    private static DomainUserRepository instance;

    private DomainUserRepositoryProvider() {
    }

    public static synchronized DomainUserRepository get() {
        if (instance == null) {
            try {
                final Object factory = PersistenceContext.repositories();
                final Method method = factory.getClass().getMethod("domainUsers");
                instance = (DomainUserRepository) method.invoke(factory);
            } catch (final Exception ex) {
                throw new IllegalStateException("Unable to load domain user repository from configured RepositoryFactory", ex);
            }
        }
        return instance;
    }
}
