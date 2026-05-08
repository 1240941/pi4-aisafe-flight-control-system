package eapli.aicontrol.airtransportcompanymanagement.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "AIR_TRANSPORT_COMPANY", uniqueConstraints = {
        @UniqueConstraint(columnNames = "company_name")
})
public class AirTransportCompany {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "company_name", nullable = false, length = 120))
    private AirTransportCompanyName companyName;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "country_iso_code", nullable = false, length = 2))
    private CountryIsoCode country;

    protected AirTransportCompany() {
        // for ORM
    }

    public AirTransportCompany(final String companyName, final String countryIsoCode) {
        this(new AirTransportCompanyName(companyName), new CountryIsoCode(countryIsoCode));
    }

    public AirTransportCompany(final AirTransportCompanyName companyName, final CountryIsoCode country) {
        if (companyName == null) {
            throw new IllegalArgumentException("companyName must not be null");
        }
        if (country == null) {
            throw new IllegalArgumentException("country must not be null");
        }
        this.companyName = companyName;
        this.country = country;
    }

    public String companyName() {
        return companyName.name();
    }

    public String countryIsoCode() {
        return country.code();
    }
}