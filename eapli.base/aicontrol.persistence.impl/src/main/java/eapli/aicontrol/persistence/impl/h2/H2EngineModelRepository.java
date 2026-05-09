package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class H2EngineModelRepository implements EngineModelRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2EngineModelRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists ENGINE_MODEL (
                    model_name varchar(120) not null,
                    manufacturer_name varchar(120) not null,
                    type varchar(40) not null,
                    power double not null,
                    fuel varchar(80) not null,
                    efficiency double not null,
                    primary key (model_name, manufacturer_name)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize ENGINE_MODEL table in H2", ex);
        }
    }

    @Override
    public Optional<EngineModel> findByNameAndManufacturer(final String name, final String manufacturerName) {
        final String sql = """
                select model_name, manufacturer_name, type, power, fuel, efficiency
                from ENGINE_MODEL
                where lower(model_name) = lower(?) and lower(manufacturer_name) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, manufacturerName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new EngineModel(
                        rs.getString("model_name"),
                        rs.getString("manufacturer_name"),
                        EngineType.valueOf(rs.getString("type")),
                        rs.getDouble("power"),
                        rs.getString("fuel"),
                        rs.getDouble("efficiency")
                ));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query ENGINE_MODEL in H2", ex);
        }
    }

    @Override
    public boolean existsByNameAndManufacturer(final String name, final String manufacturerName) {
        return findByNameAndManufacturer(name, manufacturerName).isPresent();
    }

    @Override
    public EngineModel save(final EngineModel engineModel) {
        final String sql = """
                insert into ENGINE_MODEL(model_name, manufacturer_name, type, power, fuel, efficiency)
                values (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, engineModel.name());
            ps.setString(2, engineModel.manufacturerName());
            ps.setString(3, engineModel.type().name());
            ps.setDouble(4, engineModel.power());
            ps.setString(5, engineModel.fuel());
            ps.setDouble(6, engineModel.efficiency());
            ps.executeUpdate();
            return engineModel;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save ENGINE_MODEL in H2", ex);
        }
    }

    @Override
    public Iterable<EngineModel> findAll() {
        final String sql = """
                select model_name, manufacturer_name, type, power, fuel, efficiency
                from ENGINE_MODEL
                order by manufacturer_name, model_name
                """;
        final List<EngineModel> result = new ArrayList<>();
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new EngineModel(
                        rs.getString("model_name"),
                        rs.getString("manufacturer_name"),
                        EngineType.valueOf(rs.getString("type")),
                        rs.getDouble("power"),
                        rs.getString("fuel"),
                        rs.getDouble("efficiency")
                ));
            }
            return result;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to list ENGINE_MODEL in H2", ex);
        }
    }
}
