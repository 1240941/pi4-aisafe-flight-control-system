package eapli.aicontrol.usermanagement.domain;

public class BackofficeOperatorUser extends User {

    private String operationScope;

    protected BackofficeOperatorUser() {
    }

    public BackofficeOperatorUser(final UserEmail email, final String name, final PhoneNumber phone,
                                  final SecurityClearance security, final SkillsAssessment skills,
                                  final UserStatus status, final String operationScope) {
        super(email, name, phone, security, skills, status);
        if (operationScope == null || operationScope.isBlank()) {
            throw new IllegalArgumentException("Operation scope is required");
        }
        this.operationScope = operationScope.trim();
    }

    public String operationScope() {
        return operationScope;
    }
}
