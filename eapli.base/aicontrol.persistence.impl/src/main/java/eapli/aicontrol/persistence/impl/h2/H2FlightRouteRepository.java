package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class H2FlightRouteRepository implements FlightRouteRepository {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2FlightRouteRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists FLIGHT_ROUTE (
                    route_name varchar(8) not null,
                    company_name varchar(120) not null,
                    departure_iata varchar(3) not null,
                    departure_icao varchar(4) not null,
                    arrival_iata varchar(3) not null,
                    arrival_icao varchar(4) not null,
                    status varchar(32) not null,
                    primary key (route_name)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize FLIGHT_ROUTE table in H2", ex);
        }
    }

    @Override
    public boolean existsByRouteName(final String routeName) {
        final String sql = "select count(*) from FLIGHT_ROUTE where lower(route_name) = lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, routeName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query FLIGHT_ROUTE by name in H2", ex);
        }
    }

    @Override
    public Optional<FlightRoute> findByRouteName(final String routeName) {
        if (routeName == null || routeName.isBlank()) {
            return Optional.empty();
        }
        final String sql = """
                select route_name, company_name, departure_iata, departure_icao,
                       arrival_iata, arrival_icao, status
                from FLIGHT_ROUTE
                where lower(route_name) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, routeName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapRow(rs));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to read FLIGHT_ROUTE from H2", ex);
        }
    }

    @Override
    public FlightRoute save(final FlightRoute route) {
        final String sql = """
                insert into FLIGHT_ROUTE(route_name, company_name, departure_iata, departure_icao,
                    arrival_iata, arrival_icao, status)
                values (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, route.routeName());
            ps.setString(2, route.companyName());
            ps.setString(3, route.departureIata());
            ps.setString(4, route.departureIcao());
            ps.setString(5, route.arrivalIata());
            ps.setString(6, route.arrivalIcao());
            ps.setString(7, route.status().name());
            ps.executeUpdate();
            return route;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save FLIGHT_ROUTE in H2", ex);
        }
    }

    private static FlightRoute mapRow(final ResultSet rs) throws SQLException {
        return new FlightRoute(
                rs.getString("route_name"),
                rs.getString("company_name"),
                rs.getString("departure_iata"),
                rs.getString("departure_icao"),
                rs.getString("arrival_iata"),
                rs.getString("arrival_icao"),
                RouteStatus.valueOf(rs.getString("status")));
    }
}
