package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;

import java.lang.reflect.Method;

public final class CustomerCollaboratorRepositoryProvider {
    private CustomerCollaboratorRepositoryProvider() {}
    public static CustomerCollaboratorRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("customerCollaborators");
            return (CustomerCollaboratorRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load customer collaborator repository from configured RepositoryFactory", ex);
        }
    }
}
