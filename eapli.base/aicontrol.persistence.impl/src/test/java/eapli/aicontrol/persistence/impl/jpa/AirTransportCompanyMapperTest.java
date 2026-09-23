package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.persistence.impl.jpa.dto.AirTransportCompanyDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.AirTransportCompanyMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AirTransportCompanyMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final AirTransportCompany domain = new AirTransportCompany("SkyLines", "pt");

        final AirTransportCompanyDTO dto = AirTransportCompanyMapper.toDto(domain);
        final AirTransportCompany roundTrip = AirTransportCompanyMapper.toDomain(dto);

        assertEquals(domain.companyName(), roundTrip.companyName());
        assertEquals(domain.countryIsoCode(), roundTrip.countryIsoCode());
    }
}
