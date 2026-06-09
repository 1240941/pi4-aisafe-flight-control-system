package eapli.aicontrol.reporting.application;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;

import java.lang.reflect.Method;

public final class MonthlyStatisticsRepositoryProvider {

    private MonthlyStatisticsRepositoryProvider() {
    }

    public static MonthlyStatisticsRepository get() {
        try {
            final Object factory = PersistenceContext.repositories();
            final Method method = factory.getClass().getMethod("monthlyStatistics");
            return (MonthlyStatisticsRepository) method.invoke(factory);
        } catch (final Exception ex) {
            throw new IllegalStateException(
                    "Unable to load monthly statistics repository from configured RepositoryFactory", ex);
        }
    }
}
