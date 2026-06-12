package eapli.aicontrol;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

public class AppSettings {
    private static final Logger LOGGER = LoggerFactory.getLogger(AppSettings.class);

    private static final String PROPERTIES_RESOURCE = "application.properties";
    private static final String LOCAL_DB_PROPERTIES_RESOURCE = "database.local.properties";

    private static final String REPOSITORY_FACTORY_KEY = "persistence.repositoryFactory";
    private static final String UI_MENU_LAYOUT_KEY = "ui.menu.layout";
    private static final String PERSISTENCE_UNIT_KEY = "persistence.persistenceUnit";
    /** JPA datasource only ({@code inmemory} = H2 mem; {@code remote} = PostgreSQL). Unused when {@code InMemoryRepositoryFactory} is configured. */
    private static final String PERSISTENCE_MODE_KEY = "persistence.mode";
    private static final String WEATHER_TCP_ENABLED_KEY = "weather.tcp.enabled";
    private static final String WEATHER_TCP_PORT_KEY = "weather.tcp.port";
    private static final String REMOTE_TCP_ENABLED_KEY = "remote.tcp.enabled";
    private static final String REMOTE_TCP_PORT_KEY = "remote.tcp.port";
    private static final String REMOTE_UDP_LOGGING_ENABLED_KEY = "remote.udp.logging.enabled";
    private static final String REMOTE_UDP_LOGGING_HOST_KEY = "remote.udp.logging.host";
    private static final String REMOTE_UDP_LOGGING_PORT_KEY = "remote.udp.logging.port";
    private static final String SCHEMA_GENERATION_KEY = "jakarta.persistence.schema-generation.database.action";
    private static final String ALLOWED_EMAIL_DOMAINS_KEY = "usermanagement.allowedEmailDomains";
    private static final String DEFAULT_ALLOWED_EMAIL_DOMAINS = "aicontrol.local,aisafe.com,aisafe.local";

    private static final String SIMULATOR_ENABLED_KEY = "simulator.enabled";
    private static final String SIMULATOR_EXECUTABLE_KEY = "simulator.executable";
    private static final String SIMULATOR_TIMEOUT_SECONDS_KEY = "simulator.timeoutSeconds";
    private static final int DEFAULT_SIMULATOR_TIMEOUT_SECONDS = 120;

    private static final String JDBC_URL_KEY = "persistence.jdbc.url";
    private static final String JDBC_USER_KEY = "persistence.jdbc.user";
    private static final String JDBC_PASSWORD_KEY = "persistence.jdbc.password";
    private static final String JDBC_DRIVER_KEY = "persistence.jdbc.driver";
    private static final String HIBERNATE_DIALECT_KEY = "hibernate.dialect";

    private static final String MODE_IN_MEMORY = "inmemory";
    private static final String MODE_REMOTE = "remote";

    private static final String IN_MEMORY_JDBC_URL =
            "jdbc:h2:mem:eapliaicontrol;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
    private static final String IN_MEMORY_JDBC_USER = "sa";
    private static final String IN_MEMORY_JDBC_PASSWORD = "";
    private static final String IN_MEMORY_JDBC_DRIVER = "org.h2.Driver";
    private static final String IN_MEMORY_HIBERNATE_DIALECT = "org.hibernate.dialect.H2Dialect";

    /** Same as persistence.xml defaults for remote deployment (DEI gateway). */
    private static final String REMOTE_JDBC_URL =
            "jdbc:postgresql://vsgate-s1.dei.isep.ipp.pt:10478/postgres";
    private static final String REMOTE_JDBC_USER = "postgres";
    private static final String REMOTE_JDBC_DRIVER = "org.postgresql.Driver";
    private static final String REMOTE_HIBERNATE_DIALECT = "org.hibernate.dialect.PostgreSQLDialect";

    private final Properties applicationProperties = new Properties();

    public AppSettings() {
        loadProperties();
    }

    private void loadProperties() {
        try (var propertiesStream = classpathResource(PROPERTIES_RESOURCE)) {
            if (propertiesStream == null) {
                throw new FileNotFoundException("property file '" + PROPERTIES_RESOURCE + "' not found in classpath");
            }
            this.applicationProperties.load(propertiesStream);
        } catch (final IOException ex) {
            setDefaultProperties();
            LOGGER.warn("Loading default properties", ex);
        }
        loadOptionalLocalDatabaseProperties();
    }

    private void loadOptionalLocalDatabaseProperties() {
        try (var localStream = classpathResource(LOCAL_DB_PROPERTIES_RESOURCE)) {
            if (localStream == null) {
                return;
            }
            this.applicationProperties.load(localStream);
            LOGGER.info("Loaded {}", LOCAL_DB_PROPERTIES_RESOURCE);
        } catch (final IOException ex) {
            LOGGER.warn("Could not load {}", LOCAL_DB_PROPERTIES_RESOURCE, ex);
        }
    }

    private static InputStream classpathResource(final String resource) {
        return AppSettings.class.getClassLoader().getResourceAsStream(resource);
    }

    private void setDefaultProperties() {
        this.applicationProperties.setProperty(REPOSITORY_FACTORY_KEY,
                "eapli.aicontrol.persistence.impl.inmemory.InMemoryRepositoryFactory");
        this.applicationProperties.setProperty(UI_MENU_LAYOUT_KEY, "horizontal");
        this.applicationProperties.setProperty(PERSISTENCE_UNIT_KEY, "eapli.aicontrol");
        this.applicationProperties.setProperty(PERSISTENCE_MODE_KEY, MODE_IN_MEMORY);
    }

    public Boolean isMenuLayoutHorizontal() {
        return "horizontal".equalsIgnoreCase(this.applicationProperties.getProperty(UI_MENU_LAYOUT_KEY));
    }

    public String getPersistenceUnitName() {
        return this.applicationProperties.getProperty(PERSISTENCE_UNIT_KEY);
    }

    public String getRepositoryFactory() {
        return this.applicationProperties.getProperty(REPOSITORY_FACTORY_KEY);
    }

    public boolean isWeatherTcpServerEnabled() {
        return Boolean.parseBoolean(applicationProperties.getProperty(WEATHER_TCP_ENABLED_KEY, "true"));
    }

    public int getWeatherTcpPort() {
        return Integer.parseInt(applicationProperties.getProperty(WEATHER_TCP_PORT_KEY, "10100"));
    }

    public boolean isRemoteTcpServerEnabled() {
        return Boolean.parseBoolean(applicationProperties.getProperty(REMOTE_TCP_ENABLED_KEY, "true"));
    }

    public int getRemoteTcpPort() {
        return Integer.parseInt(applicationProperties.getProperty(REMOTE_TCP_PORT_KEY, "9000"));
    }

    public boolean isRemoteAccessUdpLoggingEnabled() {
        return Boolean.parseBoolean(applicationProperties.getProperty(REMOTE_UDP_LOGGING_ENABLED_KEY, "true"));
    }

    public String getRemoteAccessUdpLoggingHost() {
        return applicationProperties.getProperty(REMOTE_UDP_LOGGING_HOST_KEY, "localhost");
    }

    public int getRemoteAccessUdpLoggingPort() {
        return Integer.parseInt(applicationProperties.getProperty(REMOTE_UDP_LOGGING_PORT_KEY, "5000"));
    }

    public boolean isRemotePersistence() {
        return MODE_REMOTE.equalsIgnoreCase(applicationProperties.getProperty(PERSISTENCE_MODE_KEY, MODE_IN_MEMORY));
    }

    public String getJdbcUrl() {
        if (isRemotePersistence()) {
            return applicationProperties.getProperty(JDBC_URL_KEY, REMOTE_JDBC_URL);
        }
        return IN_MEMORY_JDBC_URL;
    }

    public String getJdbcUser() {
        if (isRemotePersistence()) {
            return applicationProperties.getProperty(JDBC_USER_KEY, REMOTE_JDBC_USER);
        }
        return IN_MEMORY_JDBC_USER;
    }

    public String getJdbcPassword() {
        if (isRemotePersistence()) {
            return applicationProperties.getProperty(JDBC_PASSWORD_KEY, "");
        }
        return IN_MEMORY_JDBC_PASSWORD;
    }

    public String getJdbcDriver() {
        if (isRemotePersistence()) {
            return applicationProperties.getProperty(JDBC_DRIVER_KEY, REMOTE_JDBC_DRIVER);
        }
        return IN_MEMORY_JDBC_DRIVER;
    }

    public String getHibernateDialect() {
        if (isRemotePersistence()) {
            return applicationProperties.getProperty(HIBERNATE_DIALECT_KEY, REMOTE_HIBERNATE_DIALECT);
        }
        return IN_MEMORY_HIBERNATE_DIALECT;
    }

    public Set<String> getAllowedEmailDomains() {
        final String raw = this.applicationProperties.getProperty(ALLOWED_EMAIL_DOMAINS_KEY, DEFAULT_ALLOWED_EMAIL_DOMAINS);
        return Arrays.stream(raw.split(","))
                .map(s -> s.replace("\r", "").replace("\n", "").trim())
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isSimulatorEnabled() {
        return Boolean.parseBoolean(applicationProperties.getProperty(SIMULATOR_ENABLED_KEY, "false"));
    }

    public String getSimulatorExecutable() {
        return applicationProperties.getProperty(SIMULATOR_EXECUTABLE_KEY, "").trim();
    }

    public int getSimulatorTimeoutSeconds() {
        final String raw = applicationProperties.getProperty(
                SIMULATOR_TIMEOUT_SECONDS_KEY, String.valueOf(DEFAULT_SIMULATOR_TIMEOUT_SECONDS));
        try {
            final int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : DEFAULT_SIMULATOR_TIMEOUT_SECONDS;
        } catch (final NumberFormatException ex) {
            return DEFAULT_SIMULATOR_TIMEOUT_SECONDS;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public Map getExtendedPersistenceProperties() {
        final Map ret = new HashMap();
        if (!isRemotePersistence()) {
            // JPA tests / local JPA: override persistence.xml PostgreSQL with in-memory H2.
            ret.put("jakarta.persistence.jdbc.url", getJdbcUrl());
            ret.put("jakarta.persistence.jdbc.user", getJdbcUser());
            ret.put("jakarta.persistence.jdbc.password", getJdbcPassword());
            ret.put("jakarta.persistence.jdbc.driver", getJdbcDriver());
            ret.put(HIBERNATE_DIALECT_KEY, getHibernateDialect());
            putSchemaGenerationIfSet(ret);
            return ret;
        }
        // Remote: persistence.xml holds driver, URL, user (like course example); override when set locally.
        putIfSet(ret, JDBC_PASSWORD_KEY, "jakarta.persistence.jdbc.password");
        putIfSet(ret, JDBC_URL_KEY, "jakarta.persistence.jdbc.url");
        putIfSet(ret, JDBC_USER_KEY, "jakarta.persistence.jdbc.user");
        putIfSet(ret, JDBC_DRIVER_KEY, "jakarta.persistence.jdbc.driver");
        putIfSet(ret, HIBERNATE_DIALECT_KEY, HIBERNATE_DIALECT_KEY);
        putSchemaGenerationIfSet(ret);
        return ret;
    }

    private void putSchemaGenerationIfSet(final Map ret) {
        final String schemaAction = applicationProperties.getProperty(SCHEMA_GENERATION_KEY);
        if (schemaAction != null && !schemaAction.isBlank()) {
            ret.put(SCHEMA_GENERATION_KEY, schemaAction);
        }
    }

    private void putIfSet(final Map ret, final String propertyKey, final String persistenceKey) {
        final String value = applicationProperties.getProperty(propertyKey);
        if (value != null && !value.isBlank()) {
            ret.put(persistenceKey, value.trim());
        }
    }
}
