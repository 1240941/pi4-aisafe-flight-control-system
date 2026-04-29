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
                    max_longitude double not null
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize AIR_CONTROL_AREA table in H2", ex);
        }
    }

    @Override
    public Optional<AirControlArea> findByAreaCode(final String areaCode) {
        final String sql = """
                select area_code, min_latitude, max_latitude, min_longitude, max_longitude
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
                        rs.getDouble("min_latitude"),
                        rs.getDouble("min_longitude"),
                        rs.getDouble("max_latitude"),
                        rs.getDouble("max_longitude")
                ));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query AIR_CONTROL_AREA in H2", ex);
        }
    }

    @Override
    public AirControlArea save(final AirControlArea area) {
        final String sql = """
                merge into AIR_CONTROL_AREA(area_code, min_latitude, max_latitude, min_longitude, max_longitude)
                key(area_code) values (?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, area.areaCode());
            ps.setDouble(2, area.minLatitude());
            ps.setDouble(3, area.maxLatitude());
            ps.setDouble(4, area.minLongitude());
            ps.setDouble(5, area.maxLongitude());
            ps.executeUpdate();
            return area;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save AIR_CONTROL_AREA in H2", ex);
        }
    }

    @Override
    public Iterable<AirControlArea> findAll() {
        final String sql = """
                select area_code, min_latitude, max_latitude, min_longitude, max_longitude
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
                        rs.getDouble("min_latitude"),
                        rs.getDouble("min_longitude"),
                        rs.getDouble("max_latitude"),
                        rs.getDouble("max_longitude")
                ));
            }
            return result;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to list AIR_CONTROL_AREA in H2", ex);
        }
    }
}
