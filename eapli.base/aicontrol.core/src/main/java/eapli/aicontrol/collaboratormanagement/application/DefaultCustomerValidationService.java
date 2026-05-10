package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.airportmanagement.application.H2AirControlAreaRepository;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DefaultCustomerValidationService implements CustomerValidationService {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2AirControlAreaRepository airControlAreaRepository = new H2AirControlAreaRepository();

    @Override
    public void ensureCustomerExists(final CustomerType customerType, final String customerRef) {
        if (customerRef == null || customerRef.trim().isEmpty()) {
            throw new IllegalArgumentException("customerRef must not be blank");
        }

        final String normalizedRef = customerRef.trim();
        if (customerType == CustomerType.AIR_CONTROL_AREA) {
            if (airControlAreaRepository.findByAreaCode(normalizedRef).isEmpty()) {
                throw new IllegalArgumentException("Air Control Area not found: " + normalizedRef);
            }
            return;
        }

        if (customerType == CustomerType.AIR_TRANSPORT_COMPANY && !airTransportCompanyExists(normalizedRef)) {
            throw new IllegalArgumentException("Air Transport Company not found: " + normalizedRef);
        }
    }

    private boolean airTransportCompanyExists(final String companyName) {
        final String sql = """
                select count(*) from AIR_TRANSPORT_COMPANY
                where lower(company_name) = lower(?)
                """;
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, companyName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (final SQLException ex) {
            return false;
        }
    }
}
