package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

public class H2FlightPlanRepository implements FlightPlanRepository {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    static {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("H2 Driver not found", e);
        }
    }

    public H2FlightPlanRepository() {
        ensureTable();
        ensureRegisteredTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists FLIGHT_PLAN (
                    flight_id varchar(32) primary key,
                    flight_kind varchar(20) not null,
                    leg_count int not null,
                    first_departure varchar(4) not null,
                    last_arrival varchar(4) not null,
                    source_path varchar(512)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize FLIGHT_PLAN table in H2", ex);
        }
    }

    private void ensureRegisteredTable() {
        final String ddl = """
                create table if not exists REGISTERED_FLIGHT_PLAN (
                    flight_designator varchar(32) primary key,
                    route_name varchar(64) not null,
                    aircraft_registration varchar(32) not null,
                    departure_date_time timestamp not null,
                    fuel_load double not null,
                    pilot_email varchar(255) not null,
                    plan_status varchar(32) not null,
                    plan_test_status varchar(32) not null
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize REGISTERED_FLIGHT_PLAN table in H2", ex);
        }
    }

    @Override
    public boolean existsByFlightDesignator(final String flightDesignator) {
        final String sql = """
                select count(*)
                from REGISTERED_FLIGHT_PLAN
                where lower(flight_designator) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flightDesignator.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query REGISTERED_FLIGHT_PLAN in H2", ex);
        }
    }

    @Override
    public FlightPlan saveRegistered(final FlightPlan plan) {
        final String sql = """
                insert into REGISTERED_FLIGHT_PLAN
                (flight_designator, route_name, aircraft_registration, departure_date_time,
                 fuel_load, pilot_email, plan_status, plan_test_status)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plan.flightDesignator());
            ps.setString(2, plan.routeName());
            ps.setString(3, plan.aircraftRegistration());
            ps.setTimestamp(4, Timestamp.valueOf(plan.departureDateTime()));
            ps.setDouble(5, plan.fuelLoad());
            ps.setString(6, plan.pilotEmail());
            ps.setString(7, plan.status().name());
            ps.setString(8, plan.testStatus().name());
            ps.executeUpdate();
            return plan;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save REGISTERED_FLIGHT_PLAN in H2", ex);
        }
    }

    @Override
    public boolean existsByFlightId(final String flightId) {
        final String sql = """
                select count(*)
                from FLIGHT_PLAN
                where lower(flight_id)=lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flightId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query FLIGHT_PLAN in H2", ex);
        }
    }

    @Override
    public ImportedFlightPlan save(final ImportedFlightPlan plan) {
        final String sql = """
                insert into FLIGHT_PLAN
                (flight_id, flight_kind, leg_count, first_departure, last_arrival, source_path)
                values (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plan.flightId());
            ps.setString(2, plan.kind());
            ps.setInt(3, plan.legCount());
            ps.setString(4, plan.firstDepartureAirport());
            ps.setString(5, plan.lastArrivalAirport());
            ps.setString(6, plan.sourcePath().orElse(null));
            ps.executeUpdate();
            return plan;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save FLIGHT_PLAN in H2", ex);
        }
    }

    @Override
    public Optional<ImportedFlightPlan> findByFlightId(final String flightId) {
        final String sql = """
                select flight_id, flight_kind, leg_count, first_departure, last_arrival, source_path
                from FLIGHT_PLAN
                where lower(flight_id)=lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flightId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapRow(rs));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to read FLIGHT_PLAN from H2", ex);
        }
    }

    @Override
    public Set<String> knownFlightIds() {
        final String sql = "select flight_id from FLIGHT_PLAN order by flight_id";
        final Set<String> ids = new LinkedHashSet<>();
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getString("flight_id"));
            }
            return ids;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to list FLIGHT_PLAN ids from H2", ex);
        }
    }

    private static ImportedFlightPlan mapRow(final ResultSet rs) throws SQLException {
        return new ImportedFlightPlan(
                rs.getString("flight_id"),
                rs.getString("flight_kind"),
                rs.getInt("leg_count"),
                rs.getString("first_departure"),
                rs.getString("last_arrival"),
                Optional.ofNullable(rs.getString("source_path"))
        );
    }
}
