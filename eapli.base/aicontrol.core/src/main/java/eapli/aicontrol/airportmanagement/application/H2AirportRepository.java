package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class H2AirportRepository implements AirportRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2AirportRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists AIRPORT (
                    id bigint auto_increment primary key,
                    name varchar(120) not null,
                    town varchar(120) not null,
                    iata_code varchar(3) not null unique,
                    icao_code varchar(4) not null unique,
                    latitude double not null,
                    longitude double not null,
                    elevation_in_meters double not null,
                    air_control_area_id varchar(120) not null
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize AIRPORT table in H2", ex);
        }
    }

    @Override
    public boolean existsByIataCode(final String iataCode) {
        final String sql = "select count(*) from AIRPORT where lower(iata_code) = lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, iataCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query AIRPORT iata code in H2", ex);
        }
    }

    @Override
    public boolean existsByIcaoCode(final String icaoCode) {
        final String sql = "select count(*) from AIRPORT where lower(icao_code) = lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, icaoCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query AIRPORT icao code in H2", ex);
        }
    }

    @Override
    public Airport save(final Airport airport) {
        final String sql = """
                insert into AIRPORT(name, town, iata_code, icao_code, latitude, longitude, elevation_in_meters, air_control_area_id)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, airport.name());
            ps.setString(2, airport.town());
            ps.setString(3, airport.iataCode());
            ps.setString(4, airport.icaoCode());
            ps.setDouble(5, airport.coordinates().latitude());
            ps.setDouble(6, airport.coordinates().longitude());
            ps.setDouble(7, airport.elevationInMeters());
            ps.setString(8, airport.airControlAreaId());
            ps.executeUpdate();
            return airport;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save AIRPORT in H2", ex);
        }
    }

    @Override
    public Iterable<Airport> findAll() {
        final String sql = """
                select name, town, iata_code, icao_code, latitude, longitude, elevation_in_meters, air_control_area_id
                from AIRPORT
                order by name
                """;
        final List<Airport> result = new ArrayList<>();
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Airport(
                        rs.getString("name"),
                        rs.getString("town"),
                        rs.getString("iata_code"),
                        rs.getString("icao_code"),
                        new AirportCoordinates(rs.getDouble("latitude"), rs.getDouble("longitude")),
                        rs.getDouble("elevation_in_meters"),
                        rs.getString("air_control_area_id")
                ));
            }
            return result;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to list AIRPORT in H2", ex);
        }
    }
}
