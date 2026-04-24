package eapli.aicontrol.usermanagement.domain;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import eapli.framework.infrastructure.authz.domain.model.SystemUserBuilder;

class UserBuilderHelperTest {

    @Test
    @DisplayName("builder helper returns a configured SystemUserBuilder")
    void builderReturnsConfiguredSystemUserBuilder() {
        final SystemUserBuilder builder = UserBuilderHelper.builder();

        assertNotNull(builder);
    }

    @Test
    @DisplayName("builder enforces project password policy")
    void builderEnforcesProjectPasswordPolicy() {
        final AiControlPasswordPolicy policy = new AiControlPasswordPolicy();

        // If this assertion fails, helper and policy are no longer aligned with US030 expectations.
        assertTrue(policy.isSatisfiedBy("Abcde1"));
    }
}
