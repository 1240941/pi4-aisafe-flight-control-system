package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class H2PilotRepository implements PilotRepository {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2PilotRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }


    private void ensureTable() {

        final String pilotTable = """
            create table if not exists PILOT (
                email varchar(255) primary key,
                name varchar(255) not null,
                phone varchar(50) not null,
                security_expiry date not null,
                skills_date date not null,
                status varchar(20) not null,
                company_name varchar(120) not null,
                position varchar(120) not null,
                pilot_status varchar(20) not null
            )
            """;

        final String certTable = """
            create table if not exists PILOT_CERTIFIED_MODELS (
                pilot_email varchar(255) not null,
                model_name varchar(120) not null,
                primary key (pilot_email, model_name)
            )
            """;

        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(pilotTable);
            stmt.execute(certTable);
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to initialize PILOT tables", ex);
        }
    }

    @Override
    public boolean existsByEmail(UserEmail email) {
        final String sql = "select count(*) from PILOT where lower(email) = lower(?)";

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.address());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException("Error checking pilot email", ex);
        }
    }

    @Override
    public Optional<Pilot> findByEmail(UserEmail email) {

        final String sql = """
            select *
            from PILOT
            where lower(email) = lower(?)
            """;

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.address());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) return Optional.empty();

                return Optional.of(mapPilot(rs, conn));
            }

        } catch (SQLException ex) {
            throw new IllegalStateException("Error finding pilot", ex);
        }
    }

    @Override
    public List<Pilot> findByCompanyName(String companyName) {

        final String sql = """
            select *
            from PILOT
            where lower(company_name) = lower(?)
            order by email
            """;

        List<Pilot> result = new ArrayList<>();

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, companyName.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapPilot(rs, conn));
                }
            }

            return result;

        } catch (SQLException ex) {
            throw new IllegalStateException("Error listing pilots", ex);
        }
    }

    @Override
    public Pilot save(Pilot pilot) {

        final String sql = """
            insert into PILOT (
                email, name, phone,
                security_expiry, skills_date,
                status, company_name,
                position, pilot_status
            )
            values (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pilot.email().address());
            ps.setString(2, pilot.name());
            ps.setString(3, pilot.phone().number());
            ps.setDate(4, Date.valueOf(pilot.security().expiryDate()));
            ps.setDate(5, Date.valueOf(pilot.skills().lastAssessmentDate()));
            ps.setString(6, pilot.status().name());
            ps.setString(7, pilot.companyName());
            ps.setString(8, pilot.position());
            ps.setString(9, pilot.pilotStatus().name());

            ps.executeUpdate();

            saveCertifiedModels(conn, pilot);

            return pilot;

        } catch (SQLException ex) {
            throw new IllegalStateException("Error saving pilot", ex);
        }
    }

    private void saveCertifiedModels(Connection conn, Pilot pilot) throws SQLException {

        final String sql = """
            insert into PILOT_CERTIFIED_MODELS (pilot_email, model_name)
            values (?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            for (String model : pilot.certifiedAircraftModels().modelNames()) {
                ps.setString(1, pilot.email().address());
                ps.setString(2, model);
                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    private Pilot mapPilot(ResultSet rs, Connection conn) throws SQLException {

        final String email = rs.getString("email");
        final String name = rs.getString("name");
        final String phone = rs.getString("phone");

        final java.time.LocalDate sec =
                rs.getDate("security_expiry").toLocalDate();

        final java.time.LocalDate skills =
                rs.getDate("skills_date").toLocalDate();

        final UserStatus status =
                UserStatus.valueOf(rs.getString("status"));

        final String company = rs.getString("company_name");
        final String position = rs.getString("position");

        final PilotStatus pilotStatus =
                PilotStatus.valueOf(rs.getString("pilot_status"));

        final List<String> models = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(
                "select model_name from PILOT_CERTIFIED_MODELS where pilot_email = ?")) {

            ps.setString(1, email);

            try (ResultSet rsm = ps.executeQuery()) {
                while (rsm.next()) {
                    models.add(rsm.getString("model_name"));
                }
            }
        }

        return new Pilot(
                new UserEmail(email),
                name,
                new PhoneNumber(phone),
                new SecurityClearance(sec),
                new SkillsAssessment(skills),
                status,
                company,
                position,
                new CertifiedAircraftModelNames(models),
                pilotStatus
        );
    }
}