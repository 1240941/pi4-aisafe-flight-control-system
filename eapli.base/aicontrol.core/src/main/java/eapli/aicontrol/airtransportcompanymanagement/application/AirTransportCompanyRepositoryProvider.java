package eapli.aicontrol.airtransportcompanymanagement.application;

import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
import eapli.aicontrol.infrastructure.persistence.PersistenceContext;

import java.lang.reflect.Method;

public final class AirTransportCompanyRepositoryProvider {
    private AirTransportCompanyRepositoryProvider() {
    }

    public static AirTransportCompanyRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("airTransportCompanies");
            return (AirTransportCompanyRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException("Unable to load air transport company repository from configured RepositoryFactory", ex);
        }
    }
}