package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

import java.sql.*;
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
                    altitude double not null,
                    air_control_area_id varchar(120) not null,
                    country_id varchar(120) not null
                )
                """;

        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to initialize AIRPORT table in H2", ex);
        }
    }

    @Override
    public boolean existsByIataCode(String iataCode) {
        final String sql = "select count(*) from AIRPORT where lower(iata_code)=lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, iataCode.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to query AIRPORT iata", ex);
        }
    }

    @Override
    public boolean existsByIcaoCode(String icaoCode) {
        final String sql = "select count(*) from AIRPORT where lower(icao_code)=lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, icaoCode.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to query AIRPORT icao", ex);
        }
    }

    @Override
    public boolean existsByIataCodeAndIcaoCode(final String iataCode, final String icaoCode) {
        final String sql = """
                select count(*) from AIRPORT
                where lower(iata_code) = lower(?) and lower(icao_code) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, iataCode.trim());
            ps.setString(2, icaoCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to query AIRPORT by IATA and ICAO", ex);
        }
    }

    @Override
    public Airport save(Airport airport) {
        final String sql = """
                insert into AIRPORT(name,town,iata_code,icao_code,latitude,longitude,altitude,air_control_area_id,country_id)
                values (?,?,?,?,?,?,?,?,?)
                """;

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, airport.name());
            ps.setString(2, airport.town());
            ps.setString(3, airport.iataCode());
            ps.setString(4, airport.icaoCode());
            ps.setDouble(5, airport.coordinates().latitude());
            ps.setDouble(6, airport.coordinates().longitude());
            ps.setDouble(7, airport.altitude());
            ps.setString(8, airport.airControlAreaId());
            ps.setString(9, airport.countryId());

            ps.executeUpdate();
            return airport;

        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to save AIRPORT", ex);
        }
    }

    @Override
    public Iterable<Airport> findAll() {
        final String sql = """
                select * from AIRPORT order by name
                """;

        final List<Airport> list = new ArrayList<>();

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Airport(
                        rs.getString("name"),
                        rs.getString("town"),
                        rs.getString("iata_code"),
                        rs.getString("icao_code"),
                        new AirportCoordinates(
                                rs.getDouble("latitude"),
                                rs.getDouble("longitude")
                        ),
                        rs.getDouble("altitude"),
                        rs.getString("air_control_area_id"),
                        rs.getString("country_id")
                ));
            }

            return list;

        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to list AIRPORT", ex);
        }
    }
}