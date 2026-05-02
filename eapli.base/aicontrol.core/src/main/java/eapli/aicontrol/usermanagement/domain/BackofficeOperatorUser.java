package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("BackofficeOperatorUser")
public class BackofficeOperatorUser extends User {

    @Column(name = "operation_scope")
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
