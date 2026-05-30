package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.usermanagement.domain.AdminUser;
import eapli.aicontrol.usermanagement.domain.AirControlAreaCollaborator;
import eapli.aicontrol.usermanagement.domain.AirTransportCompanyCollaborator;
import eapli.aicontrol.usermanagement.domain.BackofficeOperatorUser;
import eapli.aicontrol.usermanagement.domain.FlightControlOperator;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.User;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.domain.WeatherPerson;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

public class H2DomainUserRepository implements DomainUserRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2DomainUserRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists DOMAIN_USER (
                    email varchar(255) primary key,
                    full_name varchar(255) not null,
                    phone varchar(32) not null,
                    security_expiry date not null,
                    skills_date date not null,
                    status varchar(32) not null,
                    role varchar(64) not null,
                    role_data varchar(1024)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize DOMAIN_USER table in H2", ex);
        }
    }

    @Override
    public User save(final User user) {
        final String sql = """
                merge into DOMAIN_USER(email, full_name, phone, security_expiry, skills_date, status, role, role_data)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.email().address());
            ps.setString(2, user.name());
            ps.setString(3, user.phone().number());
            ps.setDate(4, java.sql.Date.valueOf(user.security().expiryDate()));
            ps.setDate(5, java.sql.Date.valueOf(user.skills().lastAssessmentDate()));
            ps.setString(6, user.status().name());
            ps.setString(7, user.getClass().getSimpleName());
            ps.setString(8, roleData(user));
            ps.executeUpdate();
            return user;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save DOMAIN_USER in H2", ex);
        }
    }

    @Override
    public boolean existsByEmail(final UserEmail email) {
        final String sql = "select count(*) from DOMAIN_USER where lower(email) = lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.address().trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query DOMAIN_USER in H2", ex);
        }
    }

    @Override
    public Optional<String> airTransportCompanyNameForUserEmail(final String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        final String sql = """
                select role, role_data from DOMAIN_USER where lower(email) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                final String role = rs.getString("role");
                if (!AirTransportCompanyCollaborator.class.getSimpleName().equals(role)) {
                    return Optional.empty();
                }
                final String companyName = parseRoleData(rs.getString("role_data")).get("companyName");
                return Optional.ofNullable(companyName).filter(s -> !s.isBlank());
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query DOMAIN_USER profile in H2", ex);
        }
    }

    @Override
    public Optional<Pilot> findPilotByEmail(final String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        final String sql = """
                select email, full_name, phone, security_expiry, skills_date, status, role, role_data
                from DOMAIN_USER
                where lower(email) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                if (!Pilot.class.getSimpleName().equals(rs.getString("role"))) {
                    return Optional.empty();
                }
                final Map<String, String> data = parseRoleData(rs.getString("role_data"));
                final String certified = data.get("certifiedAircraftModelIds");
                final List<String> modelIds = certified == null || certified.isBlank()
                        ? List.of()
                        : Arrays.stream(certified.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList();
                return Optional.of(new Pilot(
                        new UserEmail(rs.getString("email")),
                        rs.getString("full_name"),
                        new PhoneNumber(rs.getString("phone")),
                        new SecurityClearance(rs.getDate("security_expiry").toLocalDate()),
                        new SkillsAssessment(rs.getDate("skills_date").toLocalDate()),
                        UserStatus.valueOf(rs.getString("status")),
                        data.get("companyName"),
                        data.get("position"),
                        modelIds,
                        PilotStatus.valueOf(data.getOrDefault("pilotStatus", PilotStatus.ACTIVE.name()))));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to read pilot from DOMAIN_USER in H2", ex);
        }
    }

    private static Map<String, String> parseRoleData(final String roleData) {
        final Map<String, String> map = new HashMap<>();
        if (roleData == null || roleData.isBlank()) {
            return map;
        }
        for (final String part : roleData.split(";")) {
            final int eq = part.indexOf('=');
            if (eq > 0) {
                map.put(part.substring(0, eq).trim(), part.substring(eq + 1).trim());
            }
        }
        return map;
    }

    private String roleData(final User user) {
        final StringJoiner joiner = new StringJoiner(";");
        if (user instanceof AdminUser u) {
            joiner.add("adminScope=" + u.adminScope());
        } else if (user instanceof BackofficeOperatorUser u) {
            joiner.add("operationScope=" + u.operationScope());
        } else if (user instanceof AirTransportCompanyCollaborator u) {
            joiner.add("companyName=" + u.companyName()).add("position=" + u.position());
        } else if (user instanceof Pilot u) {
            joiner.add("companyName=" + u.companyName())
                    .add("position=" + u.position())
                    .add("pilotStatus=" + u.pilotStatus().name())
                    .add("certifiedAircraftModelIds=" + String.join(",", u.certifiedAircraftModelIds()));
        } else if (user instanceof FlightControlOperator u) {
            joiner.add("code=" + u.code()).add("position=" + u.position());
        } else if (user instanceof AirControlAreaCollaborator u) {
            joiner.add("code=" + u.code()).add("position=" + u.position());
        } else if (user instanceof WeatherPerson u) {
            joiner.add("designation=" + u.designation());
        }
        return joiner.toString();
    }
}
