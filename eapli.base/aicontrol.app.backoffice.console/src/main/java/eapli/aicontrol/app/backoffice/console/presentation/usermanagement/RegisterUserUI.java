package eapli.aicontrol.app.backoffice.console.presentation.usermanagement;

import eapli.aicontrol.usermanagement.application.RegisterUserController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * US031 — registo de utilizadores do backoffice (administrador).
 * Padrão alinhado a {@code RegisterEngineModelUI} / US056.
 */
public class RegisterUserUI extends AbstractUI {
    private final RegisterUserController controller = new RegisterUserController();

    @Override
    protected boolean doShow() {
        final String email = Console.readNonEmptyLine("Email:", "Email is required");
        final String name = Console.readNonEmptyLine("Full name:", "Name is required");
        final String phone = Console.readNonEmptyLine("Phone (international format):", "Phone is required");
        final LocalDate secExpiry = readDate("Security clearance expiry (yyyy-MM-dd):");
        final LocalDate skillsDate = readDate("Last skills assessment date (yyyy-MM-dd):");
        final String role = readRoleFromMenu();
        final Map<String, Object> payload = readRolePayload(role);

        try {
            controller.registerUser(email, name, phone, secExpiry, skillsDate, role, payload);
            System.out.println("User registered successfully.");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Unable to register: " + ex.getMessage());
        } catch (final IllegalStateException ex) {
            System.out.println("Unable to register: " + ex.getMessage());
        }
        return false;
    }

    private String readRoleFromMenu() {
        System.out.println("Select role:");
        System.out.println("1 - ADMIN");
        System.out.println("2 - BACKOFFICE_OPERATOR");
        System.out.println("3 - WEATHER_PERSON");
        System.out.println("4 - FLIGHT_CONTROL_OPERATOR");
        System.out.println("5 - AIR_CONTROL_AREA_COLLABORATOR");
        System.out.println("6 - AIR_TRANSPORT_COMPANY_COLLABORATOR");
        System.out.println("7 - PILOT");
        while (true) {
            final int opt = Console.readInteger("Option (1-7):");
            switch (opt) {
                case 1 -> {
                    return "ADMIN";
                }
                case 2 -> {
                    return "BACKOFFICE_OPERATOR";
                }
                case 3 -> {
                    return "WEATHER_PERSON";
                }
                case 4 -> {
                    return "FLIGHT_CONTROL_OPERATOR";
                }
                case 5 -> {
                    return "AIR_CONTROL_AREA_COLLABORATOR";
                }
                case 6 -> {
                    return "AIR_TRANSPORT_COMPANY_COLLABORATOR";
                }
                case 7 -> {
                    return "PILOT";
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private Map<String, Object> readRolePayload(final String role) {
        final Map<String, Object> map = new HashMap<>();
        final String password = Console.readLine("Password (empty = default Password1):");
        if (password != null && !password.isBlank()) {
            map.put("password", password);
        }
        final String r = role.toUpperCase(Locale.ROOT);
        switch (r) {
            case "ADMIN" -> map.put("adminScope", Console.readNonEmptyLine("Admin scope:", "Required"));
            case "BACKOFFICE_OPERATOR" -> map.put("operationScope", Console.readNonEmptyLine("Operation scope:", "Required"));
            case "WEATHER_PERSON" -> map.put("designation", Console.readNonEmptyLine("Designation:", "Required"));
            case "FLIGHT_CONTROL_OPERATOR", "AIR_CONTROL_AREA_COLLABORATOR" -> {
                map.put("code", Console.readNonEmptyLine("Area / control code:", "Required"));
                map.put("position", Console.readNonEmptyLine("Position:", "Required"));
            }
            case "AIR_TRANSPORT_COMPANY_COLLABORATOR" -> {
                map.put("companyName", Console.readNonEmptyLine("Company name:", "Required"));
                map.put("position", Console.readNonEmptyLine("Position:", "Required"));
            }
            case "PILOT" -> {
                map.put("companyName", Console.readNonEmptyLine("Company name:", "Required"));
                map.put("position", Console.readNonEmptyLine("Position:", "Required"));
                final String models = Console.readNonEmptyLine("Certified aircraft models (comma-separated):", "At least one model");
                map.put("certifiedAircraftModelIds", parseModelList(models));
                map.put("pilotStatus", readPilotStatus());
            }
            default -> {
            }
        }
        return map;
    }

    private static String readPilotStatus() {
        while (true) {
            final String s = Console.readLine("Pilot status (ACTIVE/INACTIVE) [ACTIVE]:");
            if (s == null || s.isBlank()) {
                return "ACTIVE";
            }
            final String u = s.trim().toUpperCase(Locale.ROOT);
            if ("ACTIVE".equals(u) || "INACTIVE".equals(u)) {
                return u;
            }
            System.out.println("Use ACTIVE or INACTIVE.");
        }
    }

    private static List<String> parseModelList(final String models) {
        final List<String> list = new ArrayList<>();
        for (final String p : models.split(",")) {
            final String t = p.trim();
            if (!t.isEmpty()) {
                list.add(t);
            }
        }
        return list;
    }

    private static LocalDate readDate(final String prompt) {
        while (true) {
            final String line = Console.readNonEmptyLine(prompt, "Date is required");
            try {
                return LocalDate.parse(line.trim());
            } catch (final DateTimeParseException ex) {
                System.out.println("Invalid date. Use yyyy-MM-dd.");
            }
        }
    }

    @Override
    public String headline() {
        return "Register user (US031)";
    }
}
