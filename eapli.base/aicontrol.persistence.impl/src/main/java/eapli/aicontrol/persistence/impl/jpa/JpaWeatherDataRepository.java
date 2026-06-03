package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.persistence.impl.jpa.dto.WeatherDataDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.WeatherDataMapper;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JpaWeatherDataRepository implements WeatherDataRepository {

    private final WeatherDataDtoJpaRepository jpa = new WeatherDataDtoJpaRepository();

    @Override
    public WeatherData save(final WeatherData data) {
        jpa.save(WeatherDataMapper.toDto(data));
        return data;
    }

    @Override
    public Iterable<WeatherData> findAll() {
        return jpa.findAllOrderedByObservationDesc().stream().map(WeatherDataMapper::toDomain).toList();
    }

    @Override
    public Iterable<WeatherData> findByAreaCodeAndDay(final String areaCode, final LocalDate day) {
        return jpa.findByAreaCodeAndDay(areaCode, day).stream().map(WeatherDataMapper::toDomain).toList();
    }

    void deleteAllForTests() {
        jpa.clearAll();
    }

    private static final class WeatherDataDtoJpaRepository
            extends AiControlJpaRepositoryBase<WeatherDataDTO, Long, Long> {

        WeatherDataDtoJpaRepository() {
            super("id");
        }

        List<WeatherDataDTO> findAllOrderedByObservationDesc() {
            return entityManager().createQuery(
                    "SELECT w FROM WeatherDataDTO w ORDER BY w.observationAt DESC",
                    WeatherDataDTO.class).getResultList();
        }

        List<WeatherDataDTO> findByAreaCodeAndDay(final String areaCode, final LocalDate day) {
            final LocalDateTime dayStart = day.atStartOfDay();
            final LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
            final TypedQuery<WeatherDataDTO> query = entityManager().createQuery(
                    """
                            SELECT w FROM WeatherDataDTO w
                            WHERE w.areaCode = :areaCode
                              AND w.observationAt >= :dayStart
                              AND w.observationAt < :dayEnd
                            ORDER BY w.observationAt ASC
                            """,
                    WeatherDataDTO.class);
            query.setParameter("areaCode", areaCode);
            query.setParameter("dayStart", dayStart);
            query.setParameter("dayEnd", dayEnd);
            return query.getResultList();
        }

        void clearAll() {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.createQuery("DELETE FROM WeatherDataDTO").executeUpdate();
                em.getTransaction().commit();
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
        }
    }
}
