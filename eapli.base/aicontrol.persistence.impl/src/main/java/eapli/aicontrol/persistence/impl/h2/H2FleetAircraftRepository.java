package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class H2FleetAircraftRepository implements FleetAircraftRepository {

    /** Operational flight rows used for US071 pending-flight guard (minimal until full Flight aggregate exists). */
    static final String FLIGHT_STATUS_PENDING = "PENDING";
    static final String FLIGHT_STATUS_COMPLETED = "COMPLETED";
    static final String FLIGHT_STATUS_CANCELLED = "CANCELLED";

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2FleetAircraftRepository() {
        ensureTable();
        ensureFleetAircraftExtraColumns();
        ensureOperationalFlightTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists FLEET_AIRCRAFT (
                    registration varchar(32) not null,
                    company_name varchar(120) not null,
                    model_name varchar(120) not null,
                    manufacturer_name varchar(120) not null,
                    manufacture_date date not null,
                    operational_status varchar(32) not null,
                    primary key (registration)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize FLEET_AIRCRAFT table in H2", ex);
        }
    }

    private void ensureFleetAircraftExtraColumns() {
        final String[] alters = {
                "alter table FLEET_AIRCRAFT add column if not exists country_iso_code varchar(2) default 'PT' not null",
                "alter table FLEET_AIRCRAFT add column if not exists engine_model_name varchar(120) default 'N/A' not null",
                "alter table FLEET_AIRCRAFT add column if not exists engine_manufacturer_name varchar(120) default 'N/A' not null",
                "alter table FLEET_AIRCRAFT add column if not exists economy_seats int default 0 not null",
                "alter table FLEET_AIRCRAFT add column if not exists business_seats int default 0 not null",
                "alter table FLEET_AIRCRAFT add column if not exists first_seats int default 0 not null"
        };
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            for (final String sql : alters) {
                stmt.execute(sql);
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to evolve FLEET_AIRCRAFT table in H2", ex);
        }
    }

    private void ensureOperationalFlightTable() {
        final String ddl = """
                create table if not exists OPERATIONAL_FLIGHT (
                    id bigint auto_increment primary key,
                    registration varchar(32) not null,
                    company_name varchar(120) not null,
                    status varchar(32) not null
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize OPERATIONAL_FLIGHT table in H2", ex);
        }
    }

    @Override
    public boolean existsByRegistration(final String registration) {
        final String sql = "select count(*) from FLEET_AIRCRAFT where lower(registration) = lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registration.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query FLEET_AIRCRAFT registration in H2", ex);
        }
    }

    @Override
    public FleetAircraft save(final FleetAircraft aircraft) {
        final String sql = """
                merge into FLEET_AIRCRAFT(registration, company_name, model_name, manufacturer_name,
                    manufacture_date, operational_status, country_iso_code, engine_model_name,
                    engine_manufacturer_name, economy_seats, business_seats, first_seats)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, aircraft.registration());
            ps.setString(2, aircraft.companyName());
            ps.setString(3, aircraft.modelName());
            ps.setString(4, aircraft.manufacturerName());
            ps.setDate(5, Date.valueOf(aircraft.manufactureDate()));
            ps.setString(6, aircraft.operationalStatus().name());
            ps.setString(7, aircraft.countryIsoCode());
            ps.setString(8, aircraft.engineModelName());
            ps.setString(9, aircraft.engineManufacturerName());
            ps.setInt(10, aircraft.economySeats());
            ps.setInt(11, aircraft.businessSeats());
            ps.setInt(12, aircraft.firstSeats());
            ps.executeUpdate();
            return aircraft;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save FLEET_AIRCRAFT in H2", ex);
        }
    }

    @Override
    public List<FleetAircraft> listByCompany(final String companyName) {
        return queryWithFilters(companyName, null, null, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndModel(final String companyName, final String modelName) {
        return queryWithFilters(companyName, modelName, null, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndMaker(final String companyName, final String manufacturerName) {
        return queryWithFilters(companyName, null, manufacturerName, null);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndCapacity(final String companyName, final int maxPassengerSeats) {
        return queryWithFilters(companyName, null, null, maxPassengerSeats);
    }

    @Override
    public List<FleetAircraft> listByCompanyAndAgeYears(final String companyName, final int ageYears) {
        final LocalDate today = LocalDate.now();
        final List<FleetAircraft> all = queryWithFilters(companyName, null, null, null);
        final List<FleetAircraft> result = new ArrayList<>();
        for (final FleetAircraft a : all) {
            if (a.ageInYearsAt(today) == ageYears) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public Optional<FleetAircraft> findByRegistrationAndCompany(final String registration, final String companyName) {
        final String sql = baseSelect() + """
                where lower(f.registration) = lower(?)
                  and lower(f.company_name) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registration.trim());
            ps.setString(2, companyName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query fleet aircraft by registration/company in H2", ex);
        }
    }

    @Override
    public boolean hasPendingFlightsFor(final String registration, final String companyName) {
        final String sql = """
                select 1 from OPERATIONAL_FLIGHT
                where lower(registration) = lower(?)
                  and lower(company_name) = lower(?)
                  and status = ?
                limit 1
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registration.trim());
            ps.setString(2, companyName.trim());
            ps.setString(3, FLIGHT_STATUS_PENDING);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query OPERATIONAL_FLIGHT in H2", ex);
        }
    }

    private static String baseSelect() {
        return """
                select f.registration, f.company_name, f.model_name, f.manufacturer_name,
                       m.max_passenger_seats, f.manufacture_date, f.operational_status,
                       f.country_iso_code, f.engine_model_name, f.engine_manufacturer_name,
                       f.economy_seats, f.business_seats, f.first_seats
                from FLEET_AIRCRAFT f
                join AIRCRAFT_MODEL m
                  on lower(f.model_name) = lower(m.model_name)
                 and lower(f.manufacturer_name) = lower(m.manufacturer_name)
                """;
    }

    private List<FleetAircraft> queryWithFilters(final String companyName, final String modelName,
                                                 final String manufacturerName, final Integer capacity) {
        final StringBuilder sql = new StringBuilder(baseSelect());
        sql.append("where lower(f.company_name) = lower(?)");
        if (modelName != null) {
            sql.append(" and lower(f.model_name) = lower(?)");
        }
        if (manufacturerName != null) {
            sql.append(" and lower(f.manufacturer_name) = lower(?)");
        }
        if (capacity != null) {
            sql.append(" and m.max_passenger_seats = ?");
        }
        sql.append(" order by f.registration");
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, companyName.trim());
            if (modelName != null) {
                ps.setString(i++, modelName.trim());
            }
            if (manufacturerName != null) {
                ps.setString(i++, manufacturerName.trim());
            }
            if (capacity != null) {
                ps.setInt(i++, capacity);
            }
            try (ResultSet rs = ps.executeQuery()) {
                final List<FleetAircraft> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query FLEET_AIRCRAFT in H2", ex);
        }
    }

    private static FleetAircraft mapRow(final ResultSet rs) throws SQLException {
        final Date md = rs.getDate("manufacture_date");
        final LocalDate manufactureDate = md == null ? null : md.toLocalDate();
        return new FleetAircraft(
                rs.getString("registration"),
                rs.getString("company_name"),
                rs.getString("model_name"),
                rs.getString("manufacturer_name"),
                rs.getInt("max_passenger_seats"),
                manufactureDate,
                OperationalStatus.valueOf(rs.getString("operational_status")),
                rs.getString("country_iso_code"),
                rs.getString("engine_model_name"),
                rs.getString("engine_manufacturer_name"),
                rs.getInt("economy_seats"),
                rs.getInt("business_seats"),
                rs.getInt("first_seats"));
    }
}
