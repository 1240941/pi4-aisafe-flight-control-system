package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class H2AirControlAreaRepository implements AirControlAreaRepository {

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

    public H2AirControlAreaRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(
                JDBC_URL,
                JDBC_USER,
                JDBC_PASSWORD
        );
    }

    private void ensureTable() {

        final String ddl = """
                create table if not exists AIR_CONTROL_AREA (
                    id bigint auto_increment primary key,
                    area_code varchar(10) not null unique,
                    min_fuel double not null,
                    lat1 double not null,
                    lon1 double not null,
                    lat2 double not null,
                    lon2 double not null
                )
                """;

        try (Connection conn = connection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(ddl);

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Unable to initialize AIR_CONTROL_AREA",
                    ex
            );
        }
    }

    @Override
    public boolean existsByAreaCode(String areaCode) {

        final String sql = """
                select count(*)
                from AIR_CONTROL_AREA
                where lower(area_code)=lower(?)
                """;

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, areaCode.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Unable to query AIR_CONTROL_AREA",
                    ex
            );
        }
    }

    @Override
    public AirControlArea save(AirControlArea area) {

        final String sql = """
                insert into AIR_CONTROL_AREA
                (area_code,min_fuel,lat1,lon1,lat2,lon2)
                values (?,?,?,?,?,?)
                """;

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, area.areaCode());
            ps.setDouble(2, area.minFuelAtArrival());
            ps.setDouble(3, area.minLatitude());
            ps.setDouble(4, area.minLongitude());
            ps.setDouble(5, area.maxLatitude());
            ps.setDouble(6, area.maxLongitude());

            ps.executeUpdate();

            return area;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Unable to save AIR_CONTROL_AREA",
                    ex
            );
        }
    }

    @Override
    public Optional<AirControlArea> findByAreaCode(String areaCode) {

        final String sql = """
                select *
                from AIR_CONTROL_AREA
                where lower(area_code)=lower(?)
                """;

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, areaCode.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return Optional.empty();
                }

                return Optional.of(
                        new AirControlArea(
                                rs.getString("area_code"),
                                rs.getDouble("lat1"),
                                rs.getDouble("lon1"),
                                rs.getDouble("lat2"),
                                rs.getDouble("lon2"),
                                rs.getDouble("min_fuel")
                        )
                );
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Unable to read AIR_CONTROL_AREA",
                    ex
            );
        }
    }

    @Override
    public Iterable<AirControlArea> findAll() {

        final String sql = """
                select *
                from AIR_CONTROL_AREA
                order by area_code
                """;

        final List<AirControlArea> list = new ArrayList<>();

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(
                        new AirControlArea(
                                rs.getString("area_code"),
                                rs.getDouble("lat1"),
                                rs.getDouble("lon1"),
                                rs.getDouble("lat2"),
                                rs.getDouble("lon2"),
                                rs.getDouble("min_fuel")
                        )
                );
            }

            return list;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Unable to list AIR_CONTROL_AREA",
                    ex
            );
        }
    }
}