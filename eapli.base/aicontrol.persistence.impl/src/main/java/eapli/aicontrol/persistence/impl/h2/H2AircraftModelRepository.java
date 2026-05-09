package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModelId;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class H2AircraftModelRepository implements AircraftModelRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2AircraftModelRepository() {
        ensureTables();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTables() {
        final String ddlAircraft = """
                create table if not exists AIRCRAFT_MODEL (
                    model_name varchar(120) not null,
                    manufacturer_name varchar(120) not null,
                    aircraft_type varchar(40) not null,
                    max_passenger_seats int not null,
                    max_fuel_capacity double not null,
                    max_range double not null,
                    operating_empty_weight double not null,
                    max_takeoff_weight double not null,
                    max_landing_weight double not null,
                    lift_coefficient double not null,
                    drag_coefficient double not null,
                    wing_area double not null,
                    service_ceiling double not null,
                    cruise_speed double not null,
                    primary key (model_name, manufacturer_name)
                )
                """;
        final String ddlEngines = """
                create table if not exists AIRCRAFT_MODEL_CERTIFIED_ENGINE (
                    aircraft_model_name varchar(120) not null,
                    aircraft_manufacturer_name varchar(120) not null,
                    engine_model_name varchar(120) not null,
                    engine_manufacturer_name varchar(120) not null,
                    primary key (aircraft_model_name, aircraft_manufacturer_name, engine_model_name, engine_manufacturer_name)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddlAircraft);
            stmt.execute(ddlEngines);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize AIRCRAFT_MODEL tables in H2", ex);
        }
    }

    @Override
    public Optional<AircraftModel> ofIdentity(final String modelName) {
        final String sql = """
                select manufacturer_name from AIRCRAFT_MODEL
                where lower(model_name) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, modelName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                final List<String> manufacturers = new ArrayList<>();
                while (rs.next()) {
                    manufacturers.add(rs.getString("manufacturer_name"));
                }
                if (manufacturers.isEmpty()) {
                    return Optional.empty();
                }
                if (manufacturers.size() > 1) {
                    throw new IllegalStateException(
                            "Multiple aircraft models share the same name; use findByNameAndManufacturer");
                }
                return findByNameAndManufacturer(modelName, manufacturers.getFirst());
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query AIRCRAFT_MODEL by model name in H2", ex);
        }
    }

    @Override
    public Optional<AircraftModel> findByNameAndManufacturer(final String modelName, final String manufacturerName) {
        final String sql = """
                select model_name, manufacturer_name, aircraft_type, max_passenger_seats, max_fuel_capacity,
                       max_range, operating_empty_weight, max_takeoff_weight, max_landing_weight,
                       lift_coefficient, drag_coefficient, wing_area, service_ceiling, cruise_speed
                from AIRCRAFT_MODEL
                where lower(model_name) = lower(?) and lower(manufacturer_name) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, modelName.trim());
            ps.setString(2, manufacturerName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                final String mName = rs.getString("model_name");
                final String mfr = rs.getString("manufacturer_name");
                final AircraftType type = AircraftType.valueOf(rs.getString("aircraft_type"));
                final int seats = rs.getInt("max_passenger_seats");
                final double fuel = rs.getDouble("max_fuel_capacity");
                final double range = rs.getDouble("max_range");
                final double oew = rs.getDouble("operating_empty_weight");
                final double mtow = rs.getDouble("max_takeoff_weight");
                final double mlw = rs.getDouble("max_landing_weight");
                final double lift = rs.getDouble("lift_coefficient");
                final double drag = rs.getDouble("drag_coefficient");
                final double wing = rs.getDouble("wing_area");
                final double ceiling = rs.getDouble("service_ceiling");
                final double speed = rs.getDouble("cruise_speed");
                final List<CertifiedEngineReference> engines = loadCertifiedEngines(conn, mName, mfr);
                return Optional.of(AircraftModel.restore(new AircraftModelId(mName, mfr), type, seats, fuel, range,
                        oew, mtow, mlw, lift, drag, wing, ceiling, speed, engines));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query AIRCRAFT_MODEL in H2", ex);
        }
    }

    private static List<CertifiedEngineReference> loadCertifiedEngines(final Connection conn, final String modelName,
                                                                       final String manufacturerName)
            throws SQLException {
        final String sql = """
                select engine_model_name, engine_manufacturer_name
                from AIRCRAFT_MODEL_CERTIFIED_ENGINE
                where lower(aircraft_model_name) = lower(?) and lower(aircraft_manufacturer_name) = lower(?)
                order by engine_model_name
                """;
        final List<CertifiedEngineReference> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, modelName);
            ps.setString(2, manufacturerName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CertifiedEngineReference(
                            rs.getString("engine_model_name"),
                            rs.getString("engine_manufacturer_name")));
                }
            }
        }
        return list;
    }

    @Override
    public AircraftModel save(final AircraftModel aircraftModel) {
        final String merge = """
                merge into AIRCRAFT_MODEL (model_name, manufacturer_name, aircraft_type, max_passenger_seats,
                    max_fuel_capacity, max_range, operating_empty_weight, max_takeoff_weight, max_landing_weight,
                    lift_coefficient, drag_coefficient, wing_area, service_ceiling, cruise_speed)
                key (model_name, manufacturer_name)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(merge)) {
                    ps.setString(1, aircraftModel.modelName());
                    ps.setString(2, aircraftModel.manufacturerName());
                    ps.setString(3, aircraftModel.type().name());
                    ps.setInt(4, aircraftModel.maxPassengerSeats());
                    ps.setDouble(5, aircraftModel.maxFuelCapacity());
                    ps.setDouble(6, aircraftModel.maxRange());
                    ps.setDouble(7, aircraftModel.operatingEmptyWeight());
                    ps.setDouble(8, aircraftModel.maxTakeoffWeight());
                    ps.setDouble(9, aircraftModel.maxLandingWeight());
                    ps.setDouble(10, aircraftModel.liftCoefficient());
                    ps.setDouble(11, aircraftModel.dragCoefficient());
                    ps.setDouble(12, aircraftModel.wingArea());
                    ps.setDouble(13, aircraftModel.serviceCeiling());
                    ps.setDouble(14, aircraftModel.cruiseSpeed());
                    ps.executeUpdate();
                }
                deleteCertifiedEngines(conn, aircraftModel.modelName(), aircraftModel.manufacturerName());
                insertCertifiedEngines(conn, aircraftModel);
                conn.commit();
                return aircraftModel;
            } catch (final SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save AIRCRAFT_MODEL in H2", ex);
        }
    }

    private static void deleteCertifiedEngines(final Connection conn, final String modelName,
                                               final String manufacturerName) throws SQLException {
        final String sql = """
                delete from AIRCRAFT_MODEL_CERTIFIED_ENGINE
                where lower(aircraft_model_name) = lower(?) and lower(aircraft_manufacturer_name) = lower(?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, modelName);
            ps.setString(2, manufacturerName);
            ps.executeUpdate();
        }
    }

    private static void insertCertifiedEngines(final Connection conn, final AircraftModel aircraftModel)
            throws SQLException {
        if (aircraftModel.certifiedEngines().isEmpty()) {
            return;
        }
        final String sql = """
                insert into AIRCRAFT_MODEL_CERTIFIED_ENGINE (
                    aircraft_model_name, aircraft_manufacturer_name, engine_model_name, engine_manufacturer_name)
                values (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (final CertifiedEngineReference ref : aircraftModel.certifiedEngines()) {
                ps.setString(1, aircraftModel.modelName());
                ps.setString(2, aircraftModel.manufacturerName());
                ps.setString(3, ref.engineModelName());
                ps.setString(4, ref.engineManufacturerName());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
