package eapli.aicontrol.pilotmanagement.domain;

import eapli.aicontrol.usermanagement.domain.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PilotTest {

    private static UserEmail email() {
        return new UserEmail("test@aicontrol.local");
    }

    private static PhoneNumber phone() {
        return new PhoneNumber("123456789");
    }

    private static SecurityClearance security() {
        return new SecurityClearance(LocalDate.now().plusDays(10));
    }

    private static SkillsAssessment skills() {
        return new SkillsAssessment(LocalDate.now().minusYears(1));
    }

    private static CertifiedAircraftModelNames models() {
        return new CertifiedAircraftModelNames(List.of("A320"));
    }

    @Test
    void createValidPilot() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        assertEquals("AirPortugal", pilot.companyName());
        assertEquals("Captain", pilot.position());
        assertEquals(PilotStatus.ACTIVE, pilot.pilotStatus());
        assertEquals(List.of("A320"), pilot.certifiedAircraftModels().modelNames());
    }

    @Test
    void rejectBlankCompanyName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "John Doe",
                        phone(),
                        security(),
                        skills(),
                        UserStatus.ACTIVE,
                        "   ",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                )
        );
    }

    @Test
    void rejectBlankPosition() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "John Doe",
                        phone(),
                        security(),
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "   ",
                        models(),
                        PilotStatus.ACTIVE
                )
        );
    }

    @Test
    void rejectNullCertifiedModels() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "John Doe",
                        phone(),
                        security(),
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        null,
                        PilotStatus.ACTIVE
                )
        );
    }

    @Test
    void defaultPilotStatusIsActiveWhenNull() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                null
        );

        assertEquals(PilotStatus.ACTIVE, pilot.pilotStatus());
    }

    @Test
    void inheritedUserValidationRejectsInvalidSecurity() {
        // security expired → should fail User.validate()
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "John Doe",
                        phone(),
                        new SecurityClearance(LocalDate.now().minusDays(1)),
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                )
        );
    }

    @Test
    void inheritedUserValidationRejectsExpiredSkills() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "John Doe",
                        phone(),
                        security(),
                        new SkillsAssessment(LocalDate.now().minusYears(6)),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                )
        );
    }

    @Test
    void ormConstructorCanBeInstantiatedViaReflection() throws Exception {
        final var ctor = Pilot.class.getDeclaredConstructor();
        ctor.setAccessible(true);

        final Pilot pilot = ctor.newInstance();
        assertNotNull(pilot);
    }

    @Test
    void certifiedModelsAreImmutableOutside() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        assertThrows(UnsupportedOperationException.class,
                () -> pilot.certifiedAircraftModels().modelNames().add("B737"));
    }

    @Test
    void companyNameIsTrimmed() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "  AirPortugal  ",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        assertEquals("AirPortugal", pilot.companyName());
    }
    @Test
    void positionIsTrimmed() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "  Captain  ",
                models(),
                PilotStatus.ACTIVE
        );

        assertEquals("Captain", pilot.position());
    }
    @Test
    void companyAndPositionCanContainSpacesInside() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "Air Portugal",
                "Senior Captain",
                models(),
                PilotStatus.ACTIVE
        );

        assertEquals("Air Portugal", pilot.companyName());
        assertEquals("Senior Captain", pilot.position());
    }
    @Test
    void explicitInactivePilotStatusIsPreserved() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.INACTIVE
        );

        assertEquals(PilotStatus.INACTIVE, pilot.pilotStatus());
    }

    @Test
    void pilotsWithDifferentEmailAreNotEqual() {

        final Pilot a = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        final Pilot b = new Pilot(
                new UserEmail("other@aicontrol.local"),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        assertNotEquals(a, b);
    }


    @Test
    void pilotRejectsNullEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pilot(
                        null,
                        "John",
                        phone(),
                        security(),
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                ));
    }

    @Test
    void pilotRejectsNullPhone() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pilot(
                        email(),
                        "John",
                        null,
                        security(),
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                ));
    }

    @Test
    void pilotAllowsNullPilotStatusDefaultsProperly() {
        Pilot pilot = new Pilot(
                email(),
                "John",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                null
        );

        assertEquals(PilotStatus.ACTIVE, pilot.pilotStatus());
    }

    @Test
    void pilotEqualsIsReflexive() {
        Pilot a = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        assertEquals(a, a);
    }





    @Test
    void pilotHashCodeConsistency() {
        Pilot p = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        int h1 = p.hashCode();
        int h2 = p.hashCode();

        assertEquals(h1, h2);
    }



    @Test
    void pilotRejectsNullName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        null,
                        phone(),
                        security(),
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                ));
    }

    @Test
    void pilotRejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "   ",
                        phone(),
                        security(),
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                ));
    }

    @Test
    void pilotRejectsNullSecurity() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "John",
                        phone(),
                        null,
                        skills(),
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                ));
    }

    @Test
    void pilotRejectsNullSkills() {
        assertThrows(IllegalArgumentException.class, () ->
                new Pilot(
                        email(),
                        "John",
                        phone(),
                        security(),
                        null,
                        UserStatus.ACTIVE,
                        "AirPortugal",
                        "Captain",
                        models(),
                        PilotStatus.ACTIVE
                ));
    }




    @Test
    void certifiedModelsIsolationBetweenPilots() {
        Pilot a = new Pilot(email(), "John", phone(), security(), skills(),
                UserStatus.ACTIVE, "AirPortugal", "Captain",
                new CertifiedAircraftModelNames(List.of("A320")), PilotStatus.ACTIVE);

        Pilot b = new Pilot(email(), "John", phone(), security(), skills(),
                UserStatus.ACTIVE, "AirPortugal", "Captain",
                new CertifiedAircraftModelNames(List.of("A320")), PilotStatus.ACTIVE);

        assertEquals(a.certifiedAircraftModels().modelNames(),
                b.certifiedAircraftModels().modelNames());
    }

    @Test
    void deactivateSetsStatusToInactive() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.ACTIVE
        );

        pilot.deactivate();

        assertEquals(PilotStatus.INACTIVE, pilot.pilotStatus());
    }

    @Test
    void deactivateRejectsAlreadyInactivePilot() {
        final Pilot pilot = new Pilot(
                email(),
                "John Doe",
                phone(),
                security(),
                skills(),
                UserStatus.ACTIVE,
                "AirPortugal",
                "Captain",
                models(),
                PilotStatus.INACTIVE
        );

        assertThrows(IllegalStateException.class, pilot::deactivate);
    }

    @Test
    void pilotStatusDefaultsOnlyWhenNull() {
        Pilot p1 = new Pilot(email(), "John", phone(), security(), skills(),
                UserStatus.ACTIVE, "AirPortugal", "Captain", models(), null);

        Pilot p2 = new Pilot(email(), "John", phone(), security(), skills(),
                UserStatus.ACTIVE, "AirPortugal", "Captain", models(), PilotStatus.INACTIVE);

        assertEquals(PilotStatus.ACTIVE, p1.pilotStatus());
        assertEquals(PilotStatus.INACTIVE, p2.pilotStatus());
    }
}