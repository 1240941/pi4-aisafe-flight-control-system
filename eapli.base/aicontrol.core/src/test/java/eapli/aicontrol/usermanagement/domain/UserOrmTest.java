package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class UserOrmTest {

    @Test
    void userHierarchyIsNotJpaEntitiesAfterPersistenceDecoupling() {
        assertFalse(User.class.isAnnotationPresent(Entity.class));
        assertFalse(Pilot.class.isAnnotationPresent(Entity.class));
        assertFalse(AdminUser.class.isAnnotationPresent(Entity.class));
        assertFalse(AirTransportCompanyCollaborator.class.isAnnotationPresent(Entity.class));
    }
}
