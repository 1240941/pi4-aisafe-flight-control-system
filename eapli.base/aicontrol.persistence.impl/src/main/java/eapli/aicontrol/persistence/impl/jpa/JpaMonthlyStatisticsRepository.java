package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.persistence.impl.jpa.dto.RegisteredFlightPlanDTO;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.Map;

public class JpaMonthlyStatisticsRepository implements MonthlyStatisticsRepository {

    private final StatisticsQueries queries = new StatisticsQueries();

    @Override
    public Map<PlanStatus, Long> countRegisteredPlansByStatusInPeriod(final String areaCode,
                                                                      final int year,
                                                                      final int month) {
        return queries.countRegisteredPlansByStatusInPeriod(areaCode, year, month);
    }

    @Override
    public long countDeparturesInPeriod(final String areaCode, final int year, final int month) {
        return queries.countDeparturesInPeriod(areaCode, year, month);
    }

    @Override
    public Map<PilotStatus, Long> countPilotsByRosterStatus(final String areaCode) {
        return queries.countPilotsByRosterStatus(areaCode);
    }

    @Override
    public long countActiveRoutes(final String areaCode) {
        return queries.countActiveRoutes(areaCode);
    }

    private static final class StatisticsQueries extends AiControlJpaRepositoryBase<RegisteredFlightPlanDTO, String, String> {

        StatisticsQueries() {
            super("flightDesignator");
        }

        Map<PlanStatus, Long> countRegisteredPlansByStatusInPeriod(final String areaCode,
                                                                   final int year,
                                                                   final int month) {
            requireAreaCode(areaCode);
            final Map<PlanStatus, Long> counts = emptyPlanStatusMap();
            final YearMonth period = YearMonth.of(year, month);
            final LocalDateTime start = period.atDay(1).atStartOfDay();
            final LocalDateTime end = period.plusMonths(1).atDay(1).atStartOfDay();

            final TypedQuery<Object[]> query = entityManager().createQuery(
                    """
                            SELECT p.planStatus, COUNT(p)
                            FROM RegisteredFlightPlanDTO p
                            WHERE p.departureDateTime >= :start
                              AND p.departureDateTime < :end
                              AND EXISTS (
                                SELECT 1 FROM FlightRouteDTO r
                                WHERE UPPER(r.routeName) = UPPER(p.routeName)
                                  AND (
                                    EXISTS (
                                      SELECT 1 FROM AirportDTO a
                                      WHERE a.iataCode = r.departureIata
                                        AND UPPER(a.airControlAreaId) = UPPER(:areaCode)
                                    )
                                    OR EXISTS (
                                      SELECT 1 FROM AirportDTO a
                                      WHERE a.iataCode = r.arrivalIata
                                        AND UPPER(a.airControlAreaId) = UPPER(:areaCode)
                                    )
                                  )
                              )
                            GROUP BY p.planStatus
                            """,
                    Object[].class);
            query.setParameter("start", start);
            query.setParameter("end", end);
            query.setParameter("areaCode", areaCode.trim());

            for (final Object[] row : query.getResultList()) {
                counts.put((PlanStatus) row[0], (Long) row[1]);
            }
            return counts;
        }

        long countDeparturesInPeriod(final String areaCode, final int year, final int month) {
            requireAreaCode(areaCode);
            final YearMonth period = YearMonth.of(year, month);
            final LocalDateTime start = period.atDay(1).atStartOfDay();
            final LocalDateTime end = period.plusMonths(1).atDay(1).atStartOfDay();

            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(p)
                            FROM RegisteredFlightPlanDTO p
                            WHERE p.departureDateTime >= :start
                              AND p.departureDateTime < :end
                              AND EXISTS (
                                SELECT 1 FROM FlightRouteDTO r
                                WHERE UPPER(r.routeName) = UPPER(p.routeName)
                                  AND (
                                    EXISTS (
                                      SELECT 1 FROM AirportDTO a
                                      WHERE a.iataCode = r.departureIata
                                        AND UPPER(a.airControlAreaId) = UPPER(:areaCode)
                                    )
                                    OR EXISTS (
                                      SELECT 1 FROM AirportDTO a
                                      WHERE a.iataCode = r.arrivalIata
                                        AND UPPER(a.airControlAreaId) = UPPER(:areaCode)
                                    )
                                  )
                              )
                            """,
                    Long.class);
            query.setParameter("start", start);
            query.setParameter("end", end);
            query.setParameter("areaCode", areaCode.trim());
            return query.getSingleResult();
        }

        Map<PilotStatus, Long> countPilotsByRosterStatus(final String areaCode) {
            requireAreaCode(areaCode);
            final Map<PilotStatus, Long> counts = emptyPilotStatusMap();
            final TypedQuery<Object[]> query = entityManager().createQuery(
                    """
                            SELECT p.pilotStatus, COUNT(p)
                            FROM PilotDTO p
                            GROUP BY p.pilotStatus
                            """,
                    Object[].class);
            for (final Object[] row : query.getResultList()) {
                counts.put((PilotStatus) row[0], (Long) row[1]);
            }
            return counts;
        }

        long countActiveRoutes(final String areaCode) {
            requireAreaCode(areaCode);
            final TypedQuery<Long> query = entityManager().createQuery(
                    """
                            SELECT COUNT(r)
                            FROM FlightRouteDTO r
                            WHERE r.status = :status
                              AND (
                                EXISTS (
                                  SELECT 1 FROM AirportDTO a
                                  WHERE a.iataCode = r.departureIata
                                    AND UPPER(a.airControlAreaId) = UPPER(:areaCode)
                                )
                                OR EXISTS (
                                  SELECT 1 FROM AirportDTO a
                                  WHERE a.iataCode = r.arrivalIata
                                    AND UPPER(a.airControlAreaId) = UPPER(:areaCode)
                                )
                              )
                            """,
                    Long.class);
            query.setParameter("status", RouteStatus.ACTIVE);
            query.setParameter("areaCode", areaCode.trim());
            return query.getSingleResult();
        }

        private static void requireAreaCode(final String areaCode) {
            if (areaCode == null || areaCode.isBlank()) {
                throw new IllegalArgumentException("area code is required");
            }
        }

        private static Map<PlanStatus, Long> emptyPlanStatusMap() {
            final Map<PlanStatus, Long> map = new EnumMap<>(PlanStatus.class);
            for (final PlanStatus status : PlanStatus.values()) {
                map.put(status, 0L);
            }
            return map;
        }

        private static Map<PilotStatus, Long> emptyPilotStatusMap() {
            final Map<PilotStatus, Long> map = new EnumMap<>(PilotStatus.class);
            for (final PilotStatus status : PilotStatus.values()) {
                map.put(status, 0L);
            }
            return map;
        }
    }
}
