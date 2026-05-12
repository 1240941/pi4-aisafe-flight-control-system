package eapli.aicontrol.app.backoffice.console.presentation.costumerscollaborator;

import eapli.aicontrol.collaboratormanagement.application.ListCustomerCollaboratorsController;
import eapli.aicontrol.collaboratormanagement.application.CustomerCollaboratorDTO;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;
import java.util.Scanner;

public class ListCustomerCollaboratorsUI extends AbstractUI {

    private final ListCustomerCollaboratorsController controller =
            new ListCustomerCollaboratorsController();

    @Override
    protected boolean doShow() {

        final Scanner scanner = new Scanner(System.in);

        System.out.println("=== List Customer Collaborators ===");

        System.out.println("Customer Type (1=Air Transport Company, 2=Air Control Area): ");
        final int typeOption = Integer.parseInt(scanner.nextLine());

        final CustomerType type = (typeOption == 1)
                ? CustomerType.AIR_TRANSPORT_COMPANY
                : CustomerType.AIR_CONTROL_AREA;

        System.out.print("Customer Reference: ");
        final String ref = scanner.nextLine();

        try {
            List<CustomerCollaboratorDTO> list =
                    controller.listCollaborators(type, ref);

            System.out.println("\n--- Collaborators ---");

            for (CustomerCollaboratorDTO dto : list) {
                System.out.println(
                        dto.email() + " | " +
                                dto.phoneNumber() + " | " +
                                dto.position()
                );
            }

            if (list.isEmpty()) {
                System.out.println("No collaborators found.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "List Customer Collaborators";
    }
}