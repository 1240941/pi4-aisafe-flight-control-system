package eapli.aicontrol.usermanagement.repositories;

public class DomainUserRepositoryProvider {
    private static final String DEFAULT_IMPL = "eapli.aicontrol.persistence.impl.h2.H2DomainUserRepository";
    private static DomainUserRepository instance;

    private DomainUserRepositoryProvider() {
    }

    public static synchronized DomainUserRepository get() {
        if (instance == null) {
            try {
                instance = (DomainUserRepository) Class.forName(DEFAULT_IMPL).getDeclaredConstructor().newInstance();
            } catch (final Exception ex) {
                throw new IllegalStateException("Unable to load repository: " + DEFAULT_IMPL, ex);
            }
        }
        return instance;
    }
}
