package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;

public final class CustomerCollaboratorRepositoryProvider {
    private static final String DEFAULT_IMPL = "eapli.aicontrol.persistence.impl.h2.H2CustomerCollaboratorRepository";
    private CustomerCollaboratorRepositoryProvider() {}
    public static CustomerCollaboratorRepository get() {
        try {
            final Object instance = Class.forName(DEFAULT_IMPL).getDeclaredConstructor().newInstance();
            return (CustomerCollaboratorRepository) instance;
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load customer collaborator repository implementation: " + DEFAULT_IMPL, ex);
        }
    }
}
