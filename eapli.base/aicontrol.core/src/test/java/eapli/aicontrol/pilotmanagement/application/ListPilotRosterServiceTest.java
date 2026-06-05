package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListPilotRosterServiceTest {

    private PilotRepository pilotRepository;
    private DomainUserRepository domainUserRepository;
    private ListPilotRosterService service;

    @BeforeAll
    static void configureAuthzRegistryForControllerInstantiation() {

        final UserRepository repoProxy =
                (UserRepository) Proxy.newProxyInstance(
                        UserRepository.class.getClassLoader(),
                        new Class<?>[]{UserRepository.class},
                        (proxy, method, args) -> {

                            final String name = method.getName();

                            if ("findAll".equals(name)
                                    || "allUsers".equals(name)
                                    || "activeUsers".equals(name)) {
                                return List.of();
                            }

                            if ("ofIdentity".equals(name)
                                    && args != null
                                    && args.length == 1
                                    && args[0] instanceof Username) {
                                return Optional.empty();
                            }

                            if ("newTransactionalContext".equals(name)
                                    || "buildTransactionalContext".equals(name)) {
                                return mock(TransactionalContext.class);
                            }

                            if (method.getReturnType().equals(Optional.class)) {
                                return Optional.empty();
                            }

                            if (method.getReturnType().equals(boolean.class)) {
                                return false;
                            }

                            if (method.getReturnType().equals(List.class)) {
                                return List.of();
                            }

                            return null;
                        });

        AuthzRegistry.configure(
                repoProxy,
                new AiControlPasswordPolicy(),
                new PlainTextEncoder()
        );
    }

    @BeforeEach
    void setUp() {
        pilotRepository = mock(PilotRepository.class);
        domainUserRepository = mock(DomainUserRepository.class);

        service = new ListPilotRosterService(
                pilotRepository,
                domainUserRepository
        );
    }



    @Test
    void listRosterReturnsPilotsWhenEverythingIsValid() {

        when(domainUserRepository.hasValidSecurityClearanceForUserEmail("user@tap.pt"))
                .thenReturn(true);

        when(domainUserRepository.airTransportCompanyNameForUserEmail("user@tap.pt"))
                .thenReturn(Optional.of("TAP"));

        Pilot p1 = mock(Pilot.class);
        Pilot p2 = mock(Pilot.class);

        when(pilotRepository.findByCompanyName("TAP"))
                .thenReturn(List.of(p1, p2));

        List<Pilot> result = service.listRoster("user@tap.pt");

        assertEquals(2, result.size());
        verify(pilotRepository).findByCompanyName("TAP");
    }



    @Test
    void listRosterRejectsNullEmail() {

        assertThrows(IllegalArgumentException.class,
                () -> service.listRoster(null));

        verifyNoInteractions(pilotRepository, domainUserRepository);
    }

    @Test
    void listRosterRejectsBlankEmail() {

        assertThrows(IllegalArgumentException.class,
                () -> service.listRoster("   "));

        verifyNoInteractions(pilotRepository, domainUserRepository);
    }



    @Test
    void listRosterRejectsInvalidSecurityClearance() {

        when(domainUserRepository.hasValidSecurityClearanceForUserEmail("user@tap.pt"))
                .thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> service.listRoster("user@tap.pt"));

        verify(domainUserRepository).hasValidSecurityClearanceForUserEmail("user@tap.pt");
        verifyNoInteractions(pilotRepository);
    }



    @Test
    void listRosterRejectsWhenCompanyIsMissing() {

        when(domainUserRepository.hasValidSecurityClearanceForUserEmail("user@tap.pt"))
                .thenReturn(true);

        when(domainUserRepository.airTransportCompanyNameForUserEmail("user@tap.pt"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> service.listRoster("user@tap.pt"));

        verifyNoInteractions(pilotRepository);
    }


    @Test
    void listRosterReturnsEmptyListWhenRepositoryReturnsNull() {

        when(domainUserRepository.hasValidSecurityClearanceForUserEmail("user@tap.pt"))
                .thenReturn(true);

        when(domainUserRepository.airTransportCompanyNameForUserEmail("user@tap.pt"))
                .thenReturn(Optional.of("TAP"));

        when(pilotRepository.findByCompanyName("TAP"))
                .thenReturn(null);

        List<Pilot> result = service.listRoster("user@tap.pt");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


    @Test
    void repositoryExceptionIsPropagated() {

        when(domainUserRepository.hasValidSecurityClearanceForUserEmail("user@tap.pt"))
                .thenReturn(true);

        when(domainUserRepository.airTransportCompanyNameForUserEmail("user@tap.pt"))
                .thenReturn(Optional.of("TAP"));

        when(pilotRepository.findByCompanyName("TAP"))
                .thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class,
                () -> service.listRoster("user@tap.pt"));
    }


    @Test
    void callsSecurityCheckBeforeRepository() {

        when(domainUserRepository.hasValidSecurityClearanceForUserEmail("user@tap.pt"))
                .thenReturn(true);

        when(domainUserRepository.airTransportCompanyNameForUserEmail("user@tap.pt"))
                .thenReturn(Optional.of("TAP"));

        when(pilotRepository.findByCompanyName("TAP"))
                .thenReturn(List.of());

        service.listRoster("user@tap.pt");

        verify(domainUserRepository).hasValidSecurityClearanceForUserEmail("user@tap.pt");
        verify(domainUserRepository).airTransportCompanyNameForUserEmail("user@tap.pt");
        verify(pilotRepository).findByCompanyName("TAP");
    }
}