package eapli.aicontrol.usermanagement.application;

import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BackofficeUserViewTest {

    @Test
    void fromMapsSystemUserFields() {
        final SystemUser user = mock(SystemUser.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
        when(user.username().toString()).thenReturn("backoffice");
        when(user.email().toString()).thenReturn("backoffice@aicontrol.local");
        when(user.name().firstName()).thenReturn("Backoffice");
        when(user.name().lastName()).thenReturn("Operator");
        when(user.isActive()).thenReturn(true);

        final BackofficeUserView view = BackofficeUserView.from(user);

        assertEquals("backoffice", view.username());
        assertEquals("backoffice@aicontrol.local", view.email());
        assertEquals("Backoffice Operator", view.name());
        assertEquals("Enabled", view.status());
    }

    @Test
    void fromRejectsNullUser() {
        assertThrows(NullPointerException.class, () -> BackofficeUserView.from(null));
    }
}
