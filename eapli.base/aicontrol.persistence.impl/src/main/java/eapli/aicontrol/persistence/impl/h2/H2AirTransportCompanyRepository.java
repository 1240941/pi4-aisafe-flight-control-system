package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class H2AirTransportCompanyRepository implements AirTransportCompanyRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2AirTransportCompanyRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists AIR_TRANSPORT_COMPANY (
                    id bigint auto_increment primary key,
                    company_name varchar(120) not null unique,
                    country_iso_code varchar(2) not null
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize AIR_TRANSPORT_COMPANY table in H2", ex);
        }
    }

    @Override
    public boolean existsByCompanyName(final String companyName) {
        final String sql = "select count(*) from AIR_TRANSPORT_COMPANY where lower(company_name) = lower(?)";
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, companyName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query AIR_TRANSPORT_COMPANY in H2", ex);
        }
    }

    @Override
    public AirTransportCompany save(final AirTransportCompany company) {
        final String sql = """
                insert into AIR_TRANSPORT_COMPANY(company_name, country_iso_code)
                values (?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, company.companyName());
            ps.setString(2, company.countryIsoCode());
            ps.executeUpdate();
            return company;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save AIR_TRANSPORT_COMPANY in H2", ex);
        }
    }

    @Override
    public Optional<AirTransportCompany> findByCompanyName(final String companyName) {
        final String sql = """
                select company_name, country_iso_code
                from AIR_TRANSPORT_COMPANY
                where lower(company_name) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, companyName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new AirTransportCompany(
                        rs.getString("company_name"),
                        rs.getString("country_iso_code")
                ));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to read AIR_TRANSPORT_COMPANY in H2", ex);
        }
    }

    @Override
    public Iterable<AirTransportCompany> findAll() {
        final String sql = """
                select company_name, country_iso_code
                from AIR_TRANSPORT_COMPANY
                order by company_name
                """;
        final List<AirTransportCompany> result = new ArrayList<>();
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new AirTransportCompany(
                        rs.getString("company_name"),
                        rs.getString("country_iso_code")
                ));
            }
            return result;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to list AIR_TRANSPORT_COMPANY in H2", ex);
        }
    }
}