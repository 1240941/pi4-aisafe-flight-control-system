package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.infrastructure.network.RemoteTcpProtocol;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteAccessServiceCodesTest {

    private DomainUserRepository previousRepository;

    @AfterEach
    void restoreRepository() throws Exception {
        setDomainUserRepository(previousRepository);
    }

    @Test
    void forRolesMapsRemoteClients() {
        assertEquals(RemoteTcpProtocol.US_WEATHER,
                RemoteAccessServiceCodes.forRoles(Set.of(AiControlRoles.WEATHER_PERSON)));
        assertEquals(RemoteTcpProtocol.US_ATCC,
                RemoteAccessServiceCodes.forRoles(Set.of(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)));
        assertEquals(RemoteTcpProtocol.US_PILOT,
                RemoteAccessServiceCodes.forRoles(Set.of(AiControlRoles.PILOT)));
    }

    @Test
    void inferFromEmailUsesAtccDomainProfile() throws Exception {
        final DomainUserRepository repo = mock(DomainUserRepository.class);
        when(repo.airTransportCompanyNameForUserEmail("atcc.aisafe@aisafe.com"))
                .thenReturn(Optional.of("AISafe"));
        stubDomainUserRepository(repo);

        assertEquals(RemoteTcpProtocol.US_ATCC,
                RemoteAccessServiceCodes.inferFromEmail("atcc.aisafe@aisafe.com"));
    }

    @Test
    void inferFromEmailUsesPilotDomainProfile() throws Exception {
        final DomainUserRepository repo = mock(DomainUserRepository.class);
        when(repo.airTransportCompanyNameForUserEmail("pilot@aisafe.com")).thenReturn(Optional.empty());
        when(repo.findPilotByEmail("pilot@aisafe.com")).thenReturn(Optional.of(mock(Pilot.class)));
        stubDomainUserRepository(repo);

        assertEquals(RemoteTcpProtocol.US_PILOT,
                RemoteAccessServiceCodes.inferFromEmail("pilot@aisafe.com"));
    }

    @Test
    void inferFromEmailDefaultsToWeatherForUnknownUser() {
        assertEquals(RemoteTcpProtocol.US_WEATHER,
                RemoteAccessServiceCodes.inferFromEmail("unknown@example.com"));
    }

    private void stubDomainUserRepository(final DomainUserRepository repo) throws Exception {
        previousRepository = getDomainUserRepository();
        setDomainUserRepository(repo);
    }

    private static DomainUserRepository getDomainUserRepository() throws Exception {
        final Field field = DomainUserRepositoryProvider.class.getDeclaredField("instance");
        field.setAccessible(true);
        return (DomainUserRepository) field.get(null);
    }

    private static void setDomainUserRepository(final DomainUserRepository repository) throws Exception {
        final Field field = DomainUserRepositoryProvider.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, repository);
    }
}
