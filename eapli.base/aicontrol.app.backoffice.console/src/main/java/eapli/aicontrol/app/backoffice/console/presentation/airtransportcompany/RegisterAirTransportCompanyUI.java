package eapli.aicontrol.app.backoffice.console.presentation.airtransportcompany;

import eapli.aicontrol.airtransportcompanymanagement.application.RegisterAirTransportCompanyController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class RegisterAirTransportCompanyUI extends AbstractUI {
    private final RegisterAirTransportCompanyController controller = new RegisterAirTransportCompanyController();

    @Override
    protected boolean doShow() {
        final String companyName = Console.readNonEmptyLine("Company name:", "Company name is mandatory");
        final String countryIsoCode = Console.readNonEmptyLine("Country ISO code (2 letters):", "Country ISO code is mandatory");

        try {
            controller.registerAirTransportCompany(companyName, countryIsoCode);
            System.out.println("Air transport company registered successfully.");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Unable to register air transport company: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Register Air Transport Company";
    }
}