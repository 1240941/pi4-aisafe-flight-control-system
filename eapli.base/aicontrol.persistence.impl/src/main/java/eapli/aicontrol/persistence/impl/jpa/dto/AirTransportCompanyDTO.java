package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "AIR_TRANSPORT_COMPANY")
public class AirTransportCompanyDTO {

    @Id
    @Column(name = "company_name", nullable = false, length = 120)
    private String companyName;

    @Column(name = "country_iso_code", nullable = false, length = 2)
    private String countryIsoCode;

    protected AirTransportCompanyDTO() {
        // JPA
    }

    public AirTransportCompanyDTO(final String companyName, final String countryIsoCode) {
        this.companyName = companyName;
        this.countryIsoCode = countryIsoCode;
    }

    public String companyName() {
        return companyName;
    }

    public String countryIsoCode() {
        return countryIsoCode;
    }
}
