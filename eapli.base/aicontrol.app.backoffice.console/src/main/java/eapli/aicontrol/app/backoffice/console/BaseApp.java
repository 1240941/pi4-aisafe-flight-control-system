package eapli.aicontrol.app.backoffice.console;

import eapli.aicontrol.Application;
import eapli.framework.infrastructure.pubsub.EventDispatcher;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;

public abstract class BaseApp {
    final EventDispatcher dispatcher = InProcessPubSub.dispatcher();
    protected static final String SEPARATOR_HR = "=====================================";

    public void run(final String[] args) {
        printHeader();
        setupEventHandlers();
        doMain(args);
        clearEventHandlers();
        printFooter();
        System.exit(0);
    }

    protected void printFooter() {
        System.out.println("\n");
        System.out.println(SEPARATOR_HR);
        System.out.println(appGoodbye());
        System.out.println(SEPARATOR_HR);
    }

    protected void printHeader() {
        System.out.println(SEPARATOR_HR);
        System.out.println(appTitle() + " " + Application.VERSION);
        System.out.println(Application.COPYRIGHT);
        System.out.println(SEPARATOR_HR);
    }

    private void clearEventHandlers() {
        doClearEventHandlers(dispatcher);
        dispatcher.shutdown();
    }

    private void setupEventHandlers() {
        doSetupEventHandlers(dispatcher);
    }

    protected abstract void doMain(final String[] args);

    protected abstract String appTitle();

    protected abstract String appGoodbye();

    protected void doClearEventHandlers(final EventDispatcher dispatcher) {
        // nothing
    }

    protected abstract void doSetupEventHandlers(EventDispatcher dispatcher);
}
