package eapli.aicontrol.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.SystemUserBuilder;
import eapli.framework.util.Utility;

@Utility
public class UserBuilderHelper {
    private UserBuilderHelper() {
        // utility
    }

    public static SystemUserBuilder builder() {
        return new SystemUserBuilder(new AiControlPasswordPolicy(), new PlainTextEncoder());
    }
}
