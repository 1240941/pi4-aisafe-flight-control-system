package eapli.aicontrol.testsupport;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.infrastructure.persistence.RepositoryFactory;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;

import java.lang.reflect.Field;

public final class PersistenceContextTestSupport {

    private static Object previousFactory;

    private PersistenceContextTestSupport() {
    }

    public static void install(final RepositoryFactory factory) {
        try {
            final Field factoryField = PersistenceContext.class.getDeclaredField("theFactory");
            factoryField.setAccessible(true);
            previousFactory = factoryField.get(null);
            factoryField.set(null, factory);
            resetDomainUserProviderCache();
        } catch (final ReflectiveOperationException ex) {
            throw new IllegalStateException("Unable to install test RepositoryFactory", ex);
        }
    }

    public static void restore() {
        try {
            final Field factoryField = PersistenceContext.class.getDeclaredField("theFactory");
            factoryField.setAccessible(true);
            factoryField.set(null, previousFactory);
            previousFactory = null;
            resetDomainUserProviderCache();
        } catch (final ReflectiveOperationException ex) {
            throw new IllegalStateException("Unable to restore RepositoryFactory", ex);
        }
    }

    private static void resetDomainUserProviderCache() throws ReflectiveOperationException {
        final Field instanceField = DomainUserRepositoryProvider.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, null);
    }
}
