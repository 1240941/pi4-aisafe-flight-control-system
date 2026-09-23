package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.FlightRouteDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.FlightRouteMapper;
import jakarta.persistence.TypedQuery;

import java.util.Locale;
import java.util.Optional;

public class JpaFlightRouteRepository implements FlightRouteRepository {

    private final FlightRouteDtoJpaRepository jpa = new FlightRouteDtoJpaRepository();

    @Override
    public boolean existsByRouteName(final String routeName) {
        return jpa.countByRouteName(routeName) > 0;
    }

    @Override
    public Optional<FlightRoute> findByRouteName(final String routeName) {
        return jpa.findByRouteName(routeName).map(FlightRouteMapper::toDomain);
    }

    @Override
    public FlightRoute save(final FlightRoute route) {
        return FlightRouteMapper.toDomain(jpa.save(FlightRouteMapper.toDto(route)));
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class FlightRouteDtoJpaRepository
            extends AiControlJpaRepositoryBase<FlightRouteDTO, String, String> {

        FlightRouteDtoJpaRepository() {
            super("routeName");
        }

        long countByRouteName(final String routeName) {
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(r) FROM FlightRouteDTO r WHERE LOWER(r.routeName) = LOWER(:routeName)",
                    Long.class);
            query.setParameter("routeName", normalizeRouteName(routeName));
            return query.getSingleResult();
        }

        Optional<FlightRouteDTO> findByRouteName(final String routeName) {
            if (routeName == null || routeName.isBlank()) {
                return Optional.empty();
            }
            final TypedQuery<FlightRouteDTO> query = entityManager().createQuery(
                    "SELECT r FROM FlightRouteDTO r WHERE LOWER(r.routeName) = LOWER(:routeName)",
                    FlightRouteDTO.class);
            query.setParameter("routeName", normalizeRouteName(routeName));
            query.setMaxResults(1);
            return query.getResultList().stream().findFirst();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM FlightRouteDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }

        private static String normalizeRouteName(final String routeName) {
            return routeName.trim().toUpperCase(Locale.ROOT);
        }
    }
}
