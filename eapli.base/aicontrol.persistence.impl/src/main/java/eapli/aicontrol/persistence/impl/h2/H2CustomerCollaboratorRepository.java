package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class H2CustomerCollaboratorRepository implements CustomerCollaboratorRepository {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public H2CustomerCollaboratorRepository() {
        ensureTable();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureTable() {
        final String ddl = """
                create table if not exists CUSTOMER_COLLABORATOR (
                    user_email varchar(200) not null,
                    customer_type varchar(40) not null,
                    customer_ref varchar(120) not null,
                    phone_number varchar(40) not null,
                    position varchar(120) not null,
                    primary key (user_email, customer_type, customer_ref)
                )
                """;
        try (Connection conn = connection(); Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to initialize CUSTOMER_COLLABORATOR table in H2", ex);
        }
    }

    @Override
    public boolean existsByEmailAndCustomer(final String email, final CustomerType customerType, final String customerRef) {
        final String sql = """
                select count(*) from CUSTOMER_COLLABORATOR
                where lower(user_email) = lower(?)
                and customer_type = ?
                and lower(customer_ref) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ps.setString(2, customerType.name());
            ps.setString(3, customerRef.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to query CUSTOMER_COLLABORATOR in H2", ex);
        }
    }

    @Override
    public CustomerCollaborator save(final CustomerCollaborator collaborator) {
        final String sql = """
                insert into CUSTOMER_COLLABORATOR(user_email, customer_type, customer_ref, phone_number, position)
                values (?, ?, ?, ?, ?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, collaborator.email());
            ps.setString(2, collaborator.customerType().name());
            ps.setString(3, collaborator.customerRef());
            ps.setString(4, collaborator.phoneNumber());
            ps.setString(5, collaborator.position());
            ps.executeUpdate();
            return collaborator;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to save CUSTOMER_COLLABORATOR in H2", ex);
        }
    }

    @Override
    public void deleteByEmailAndCustomer(final String email, final CustomerType customerType, final String customerRef) {
        final String sql = """
                delete from CUSTOMER_COLLABORATOR
                where lower(user_email) = lower(?)
                and customer_type = ?
                and lower(customer_ref) = lower(?)
                """;
        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ps.setString(2, customerType.name());
            ps.setString(3, customerRef.trim());
            ps.executeUpdate();
        } catch (final SQLException ex) {
            throw new IllegalStateException("Unable to delete CUSTOMER_COLLABORATOR in H2", ex);
        }
    }

    @Override
    public List<CustomerCollaborator> findByCustomer(CustomerType customerType, String customerRef) {
        final String sql = """
            select user_email, customer_type, customer_ref, phone_number, position
            from CUSTOMER_COLLABORATOR
            where customer_type = ?
            and lower(customer_ref) = lower(?)
            order by user_email
            """;

        final List<CustomerCollaborator> result = new ArrayList<>();

        try (Connection conn = connection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customerType.name());
            ps.setString(2, customerRef.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new CustomerCollaborator(
                            rs.getString("user_email"),
                            rs.getString("phone_number"),
                            CustomerType.valueOf(rs.getString("customer_type")),
                            rs.getString("customer_ref"),
                            rs.getString("position")
                    ));
                }
            }

            return result;

        } catch (SQLException ex) {
            throw new IllegalStateException("Find failed", ex);
        }
    }
}
