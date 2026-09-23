    package eapli.aicontrol.collaboratormanagement.application;

    import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
    import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
    import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
    import org.junit.jupiter.api.Test;

    import static org.junit.jupiter.api.Assertions.assertThrows;
    import static org.mockito.Mockito.*;

    class DefaultCustomerValidationServiceTest {

        @Test
        void ensureCustomerExistsRejectsBlankCustomerRef() {

            final AirTransportCompanyRepository companyRepo =
                    mock(AirTransportCompanyRepository.class);

            final AirControlAreaRepository areaRepo =
                    mock(AirControlAreaRepository.class);

            final DefaultCustomerValidationService service =
                    new DefaultCustomerValidationService(
                            companyRepo,
                            areaRepo
                    );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> service.ensureCustomerExists(
                            CustomerType.AIR_TRANSPORT_COMPANY,
                            " "
                    )
            );
        }

        @Test
        void ensureCustomerExistsRejectsUnknownAirTransportCompany() {

            final AirTransportCompanyRepository companyRepo =
                    mock(AirTransportCompanyRepository.class);

            final AirControlAreaRepository areaRepo =
                    mock(AirControlAreaRepository.class);

            when(companyRepo.existsByCompanyName("UNKNOWN_COMPANY"))
                    .thenReturn(false);

            final DefaultCustomerValidationService service =
                    new DefaultCustomerValidationService(
                            companyRepo,
                            areaRepo
                    );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> service.ensureCustomerExists(
                            CustomerType.AIR_TRANSPORT_COMPANY,
                            "UNKNOWN_COMPANY"
                    )
            );
        }

        @Test
        void ensureCustomerExistsRejectsUnknownAirControlArea() {

            final AirTransportCompanyRepository companyRepo =
                    mock(AirTransportCompanyRepository.class);

            final AirControlAreaRepository areaRepo =
                    mock(AirControlAreaRepository.class);

            when(areaRepo.existsByAreaCode("UNKNOWN_AREA"))
                    .thenReturn(false);

            final DefaultCustomerValidationService service =
                    new DefaultCustomerValidationService(
                            companyRepo,
                            areaRepo
                    );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> service.ensureCustomerExists(
                            CustomerType.AIR_CONTROL_AREA,
                            "UNKNOWN_AREA"
                    )
            );
        }
    }