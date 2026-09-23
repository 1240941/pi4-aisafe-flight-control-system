package eapli.aicontrol;

public final class Application {
    public static final String VERSION = "1.4.0";
    public static final String COPYRIGHT = "(C) 2016 - 2026, ISEP";

    private static final AppSettings SETTINGS = new AppSettings();

    private Application() {
        // utility
    }

    public static AppSettings settings() {
        return SETTINGS;
    }
}
