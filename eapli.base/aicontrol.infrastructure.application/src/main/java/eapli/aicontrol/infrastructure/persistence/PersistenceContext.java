package eapli.aicontrol.infrastructure.persistence;

import eapli.aicontrol.Application;
import eapli.framework.util.Utility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;

@Utility
public final class PersistenceContext {
    private static final Logger LOGGER = LoggerFactory.getLogger(PersistenceContext.class);
    private static RepositoryFactory theFactory;

    private PersistenceContext() {
        // utility
    }

    public static RepositoryFactory repositories() {
        if (theFactory == null) {
            final String factoryClassName = Application.settings().getRepositoryFactory();
            try {
                theFactory = (RepositoryFactory) Class.forName(factoryClassName).getDeclaredConstructor().newInstance();
            } catch (NoSuchMethodException | SecurityException | InstantiationException | IllegalAccessException
                     | IllegalArgumentException | InvocationTargetException | ClassNotFoundException ex) {
                LOGGER.error("Unable to load Repository Factory", ex);
                throw new IllegalStateException("Unable to load Repository Factory: " + factoryClassName, ex);
            }
        }
        return theFactory;
    }
}
