package eapli.aicontrol.airtransportcompanymanagement.domain;

public class AirTransportCompany {
    private AirTransportCompanyName companyName;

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