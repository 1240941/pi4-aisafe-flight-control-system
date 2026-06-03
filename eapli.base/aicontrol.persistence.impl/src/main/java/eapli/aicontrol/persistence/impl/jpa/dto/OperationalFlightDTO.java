package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "OPERATIONAL_FLIGHT")
public class OperationalFlightDTO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration", nullable = false, length = 32)
    private String registration;

    @Column(name = "company_name", nullable = false, length = 120)
    private String companyName;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    protected OperationalFlightDTO() {
        // JPA
    }

    public OperationalFlightDTO(final String registration, final String companyName, final String status) {
        this.registration = registration;
        this.companyName = companyName;
        this.status = status;
    }

    public Long id() {
        return id;
    }

    public String registration() {
        return registration;
    }

    public String companyName() {
        return companyName;
    }

    public String status() {
        return status;
    }
}
