package eapli.aicontrol.app.backoffice.console.presentation.pilot;

import eapli.aicontrol.pilotmanagement.application.AddPilotController;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.usermanagement.domain.*;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AddPilotUI extends AbstractUI {

    private final AddPilotController controller = new AddPilotController();

    @Override
    protected boolean doShow() {

        System.out.println("=== Add Pilot ===");

        final String email = Console.readNonEmptyLine("Email:", "Email is required");
        final String name = Console.readNonEmptyLine("Full name:", "Name is required");
        final String phone = Console.readNonEmptyLine("Phone:", "Phone is required");

        final UserEmail userEmail = new UserEmail(email);
        final PhoneNumber phoneNumber = new PhoneNumber(phone);

        final LocalDate securityDate = readDate("Security clearance expiry (yyyy-MM-dd):");
        final LocalDate skillsDate = readDate("Last skills assessment date (yyyy-MM-dd):");

        final SecurityClearance security = new SecurityClearance(securityDate);
        final SkillsAssessment skills = new SkillsAssessment(skillsDate);

        final String position = Console.readNonEmptyLine("Position:", "Position is required");

        final CertifiedAircraftModelNames certifiedModels = readCertifiedModels();

        try {
            controller.addPilot(
                    userEmail,
                    name,
                    phoneNumber,
                    security,
                    skills,
                    position,
                    certifiedModels
            );

            System.out.println("Pilot created successfully.");

        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Error: " + ex.getMessage());
        }

        return false;
    }

    /**
     * Reads certified aircraft models as comma-separated list
     */
    private CertifiedAircraftModelNames readCertifiedModels() {

        final String input = Console.readNonEmptyLine(
                "Certified aircraft models (comma-separated):",
                "At least one model required"
        );

        final List<String> models = new ArrayList<>();

        for (final String m : input.split(",")) {
            final String trimmed = m.trim();
            if (!trimmed.isBlank()) {
                models.add(trimmed);
            }
        }

        return new CertifiedAircraftModelNames(models);
    }

    /**
     * Safe LocalDate input parser
     */
    private LocalDate readDate(final String prompt) {
        while (true) {
            try {
                final String input = Console.readNonEmptyLine(prompt, "Required");
                return LocalDate.parse(input.trim());
            } catch (final DateTimeParseException ex) {
                System.out.println("Invalid date. Use format yyyy-MM-dd.");
            }
        }
    }

    @Override
    public String headline() {
        return "Add Pilot";
    }
}