package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.persistence.impl.jpa.dto.AirportDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.AirportMapper;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.List;

public class JpaAirportRepository implements AirportRepository {

    private final AirportDtoJpaRepository jpa = new AirportDtoJpaRepository();

    @Override
    public boolean existsByIataCode(final String iataCode) {
        return jpa.countByField("iataCode", iataCode) > 0;
    }

    @Override
    public boolean existsByIcaoCode(final String icaoCode) {
        return jpa.countByField("icaoCode", icaoCode) > 0;
    }

    @Override
    public boolean existsByIataCodeAndIcaoCode(final String iataCode, final String icaoCode) {
        return jpa.countByIataAndIcao(iataCode, icaoCode) > 0;
    }

    @Override
    public Airport save(final Airport airport) {
        return AirportMapper.toDomain(jpa.save(AirportMapper.toDto(airport)));
    }

    @Override
    public Iterable<Airport> findAll() {
        final List<Airport> airports = new ArrayList<>();
        for (final AirportDTO dto : jpa.findAll()) {
            airports.add(AirportMapper.toDomain(dto));
        }
        return airports;
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class AirportDtoJpaRepository extends AiControlJpaRepositoryBase<AirportDTO, Long, Long> {

        AirportDtoJpaRepository() {
            super("id");
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM AirportDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }

        long countByField(final String field, final String value) {
            final TypedQuery<Long> query = entityManager().createQuery(
                    "SELECT COUNT(a) FROM AirportDTO a WHERE LOWER(a." + field + ") = LOWER(:value)",
                    Long.class);
            query.setParameter("value", value.trim());
            return query.getSingleResult();
        }

        long countByIataAndIcao(final String iataCode, final String icaoCode) {
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(a) FROM AirportDTO a
                            WHERE LOWER(a.iataCode) = LOWER(:iata) AND LOWER(a.icaoCode) = LOWER(:icao)
                            """,
                    Long.class);
            query.setParameter("iata", iataCode.trim());
            query.setParameter("icao", icaoCode.trim());
            return query.getSingleResult();
        }
    }
}
