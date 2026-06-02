package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class H2WeatherDataRepository implements WeatherDataRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2WeatherDataRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists WEATHER_DATA (
                    id bigint auto_increment primary key,
                    area_code varchar(120) not null,
                    observation_at timestamp not null,
                    wind_direction_deg double not null,
                    wind_speed_mps double not null,
                    weather_person_email varchar(255) not null,
                    data_source_id varchar(120)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
            try {
                stmt.execute("alter table WEATHER_DATA add column data_source_id varchar(120)");
            } catch (final SQLException ignored) {
                // Column already exists in most runs; keep migration idempotent.
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize WEATHER_DATA table in H2", ex);
        }
    }

    @Override
    public WeatherData save(final WeatherData data) {
        final String sql = """
                insert into WEATHER_DATA(area_code, observation_at, wind_direction_deg, wind_speed_mps, weather_person_email, data_source_id)
                values (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.areaCode());
            ps.setTimestamp(2, Timestamp.valueOf(data.date()));
            ps.setDouble(3, data.windDirection());
            ps.setDouble(4, data.windSpeed());
            ps.setString(5, data.weatherPersonEmail());
            ps.setString(6, data.dataSourceId().orElse(null));
            ps.executeUpdate();
            return data;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save WEATHER_DATA in H2", ex);
        }
    }

    @Override
    public Iterable<WeatherData> findAll() {
        final String sql = """
                select area_code, observation_at, wind_direction_deg, wind_speed_mps, weather_person_email, data_source_id
                from WEATHER_DATA
                order by observation_at desc
                """;
        final List<WeatherData> result = new ArrayList<>();
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                final LocalDateTime date = rs.getTimestamp("observation_at").toLocalDateTime();
                result.add(new WeatherData(
                        date,
                        rs.getDouble("wind_direction_deg"),
                        rs.getDouble("wind_speed_mps"),
                        rs.getString("area_code"),
                        rs.getString("weather_person_email"),
                        rs.getString("data_source_id")
                ));
            }
            return result;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to list WEATHER_DATA in H2", ex);
        }
    }

    @Override
    public Iterable<WeatherData> findByAreaCodeAndDay(final String areaCode, final LocalDate day) {
        final LocalDateTime dayStart = day.atStartOfDay();
        final LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
        final String sql = """
                select area_code, observation_at, wind_direction_deg, wind_speed_mps, weather_person_email
                from WEATHER_DATA
                where area_code = ?
                  and observation_at >= ?
                  and observation_at < ?
                order by observation_at asc
                """;
        final List<WeatherData> result = new ArrayList<>();
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, areaCode);
            ps.setTimestamp(2, Timestamp.valueOf(dayStart));
            ps.setTimestamp(3, Timestamp.valueOf(dayEnd));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    final LocalDateTime date = rs.getTimestamp("observation_at").toLocalDateTime();
                    result.add(new WeatherData(
                            date,
                            rs.getDouble("wind_direction_deg"),
                            rs.getDouble("wind_speed_mps"),
                            rs.getString("area_code"),
                            rs.getString("weather_person_email")
                    ));
                }
            }
            return result;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query WEATHER_DATA by area and day in H2", ex);
        }
    }
}
