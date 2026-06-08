package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.persistence.impl.jpa.dto.WeatherDataDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.WeatherDataMapper;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JpaWeatherDataRepository implements WeatherDataRepository {

    private final WeatherDataDtoJpaRepository jpa = new WeatherDataDtoJpaRepository();

    @Override
    public WeatherData save(final WeatherData data) {
        jpa.save(WeatherDataMapper.toDto(data));
        return data;
    }

    @Override
    public long saveReturningId(final WeatherData data) {
        return jpa.saveReturningId(WeatherDataMapper.toDto(data));
    }

    @Override
    public Optional<WeatherData> findById(final Long id) {
        if (id == null || id <= 0) {
            return Optional.empty();
        }
        return jpa.findById(id).map(WeatherDataMapper::toDomain);
    }

    @Override
    public Iterable<WeatherData> findAll() {
        return jpa.findAllOrderedByObservationDesc().stream().map(WeatherDataMapper::toDomain).toList();
    }

    @Override
    public Iterable<WeatherData> findByAreaCodeAndDay(final String areaCode, final LocalDate day) {
        return jpa.findByAreaCodeAndDay(areaCode, day).stream().map(WeatherDataMapper::toDomain).toList();
    }

    @Override
    public Iterable<WeatherDataEntry> findEntriesByAreaCodeAndDay(final String areaCode, final LocalDate day) {
        return jpa.findByAreaCodeAndDay(areaCode, day).stream()
                .map(dto -> new WeatherDataEntry(dto.id(), WeatherDataMapper.toDomain(dto)))
                .toList();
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

        long saveReturningId(final WeatherDataDTO dto) {
            final var em = entityManager();
            em.getTransaction().begin();
            try {
                em.persist(dto);
                em.flush();
                final long id = dto.id();
                em.getTransaction().commit();
                return id;
            } catch (final RuntimeException ex) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw ex;
            }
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
