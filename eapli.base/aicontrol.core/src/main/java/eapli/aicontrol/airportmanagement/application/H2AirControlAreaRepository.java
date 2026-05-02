package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.domain.AirControlArea;
import eapli.aicontrol.airportmanagement.repositories.AirControlAreaRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class H2AirControlAreaRepository implements AirControlAreaRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2AirControlAreaRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists AIR_CONTROL_AREA (
                    area_code varchar(120) not null primary key,
                    min_latitude double not null,
                    max_latitude double not null,
                    min_longitude double not null,
                    max_longitude double not null,
                    corner_one_latitude double default 0 not null,
                    corner_one_longitude double default 0 not null,
                    corner_two_latitude double default 0 not null,
                    corner_two_longitude double default 0 not null,
                    min_fuel_at_arrival double default 0 not null
                )
                """;
        final String alterCornerOneLat = "alter table AIR_CONTROL_AREA add column if not exists corner_one_latitude double default 0 not null";
        final String alterCornerOneLon = "alter table AIR_CONTROL_AREA add column if not exists corner_one_longitude double default 0 not null";
        final String alterCornerTwoLat = "alter table AIR_CONTROL_AREA add column if not exists corner_two_latitude double default 0 not null";
        final String alterCornerTwoLon = "alter table AIR_CONTROL_AREA add column if not exists corner_two_longitude double default 0 not null";
        final String alterFuel = "alter table AIR_CONTROL_AREA add column if not exists min_fuel_at_arrival double default 0 not null";
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
            stmt.execute(alterCornerOneLat);
            stmt.execute(alterCornerOneLon);
            stmt.execute(alterCornerTwoLat);
            stmt.execute(alterCornerTwoLon);
            stmt.execute(alterFuel);
            tryExecute(stmt, "update AIR_CONTROL_AREA set corner_one_latitude = min_latitude where corner_one_latitude = 0");
            tryExecute(stmt, "update AIR_CONTROL_AREA set corner_one_longitude = min_longitude where corner_one_longitude = 0");
            tryExecute(stmt, "update AIR_CONTROL_AREA set corner_two_latitude = max_latitude where corner_two_latitude = 0");
            tryExecute(stmt, "update AIR_CONTROL_AREA set corner_two_longitude = max_longitude where corner_two_longitude = 0");
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize AIR_CONTROL_AREA table in H2", ex);
        }
    }

    @Override
    public Optional<AirControlArea> findByAreaCode(final String areaCode) {
        final String sql = """
                select area_code, corner_one_latitude, corner_one_longitude, corner_two_latitude, corner_two_longitude, min_fuel_at_arrival
                from AIR_CONTROL_AREA
                where lower(area_code) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, areaCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new AirControlArea(
                        rs.getString("area_code"),
                        rs.getDouble("corner_one_latitude"),
                        rs.getDouble("corner_one_longitude"),
                        rs.getDouble("corner_two_latitude"),
                        rs.getDouble("corner_two_longitude"),
                        rs.getDouble("min_fuel_at_arrival")
                ));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query AIR_CONTROL_AREA in H2", ex);
        }
    }

    @Override
    public AirControlArea save(final AirControlArea area) {
        final String sql = """
                merge into AIR_CONTROL_AREA(
                    area_code,
                    corner_one_latitude, corner_one_longitude, corner_two_latitude, corner_two_longitude,
                    min_latitude, max_latitude, min_longitude, max_longitude,
                    min_fuel_at_arrival
                )
                key(area_code) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, area.areaCode());
            ps.setDouble(2, area.minLatitude());
            ps.setDouble(3, area.minLongitude());
            ps.setDouble(4, area.maxLatitude());
            ps.setDouble(5, area.maxLongitude());
            ps.setDouble(6, area.minLatitude());
            ps.setDouble(7, area.maxLatitude());
            ps.setDouble(8, area.minLongitude());
            ps.setDouble(9, area.maxLongitude());
            ps.setDouble(10, area.minFuelAtArrival());
            ps.executeUpdate();
            return area;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save AIR_CONTROL_AREA in H2", ex);
        }
    }

    @Override
    public Iterable<AirControlArea> findAll() {
        final String sql = """
                select area_code, corner_one_latitude, corner_one_longitude, corner_two_latitude, corner_two_longitude, min_fuel_at_arrival
                from AIR_CONTROL_AREA
                order by area_code
                """;
        final List<AirControlArea> result = new ArrayList<>();
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new AirControlArea(
                        rs.getString("area_code"),
                        rs.getDouble("corner_one_latitude"),
                        rs.getDouble("corner_one_longitude"),
                        rs.getDouble("corner_two_latitude"),
                        rs.getDouble("corner_two_longitude"),
                        rs.getDouble("min_fuel_at_arrival")
                ));
            }
            return result;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to list AIR_CONTROL_AREA in H2", ex);
        }
    }

    private static void tryExecute(final Statement stmt, final String sql) {
        try {
            stmt.execute(sql);
        } catch (final SQLException ignored) {
            // ignore when old columns are absent
        }
    }
}
