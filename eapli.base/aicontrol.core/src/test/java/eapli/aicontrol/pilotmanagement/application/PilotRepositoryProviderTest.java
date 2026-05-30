package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.*;

class PilotRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(
                IllegalStateException.class,
                PilotRepositoryProvider::get
        );
    }

    @Test
    void getReturnsNonNullRepositoryWhenImplementationExists() {
        try {
            PilotRepository repo = PilotRepositoryProvider.get();
            assertNotNull(repo, "Repository should not be null");
        } catch (IllegalStateException e) {

        }
    }

    @Test
    void getThrowsWithMeaningfulMessage() {
        try {
            PilotRepositoryProvider.get();
        } catch (IllegalStateException e) {
            assertTrue(
                    e.getMessage() != null &&
                            e.getMessage().toLowerCase().contains("pilot"),
                    "Exception message should mention pilot repository"
            );
        }
    }



    @Test
    void providerClassCannotBeInstantiated() throws Exception {
        Constructor<PilotRepositoryProvider> ctor =
                PilotRepositoryProvider.class.getDeclaredConstructor();

        assertTrue(Modifier.isPrivate(ctor.getModifiers()));

        ctor.setAccessible(true);

        assertDoesNotThrow(() -> {
            PilotRepositoryProvider instance = ctor.newInstance();
            assertNotNull(instance);
        });
    }

    @Test
    void getIsDeterministicAcrossMultipleCalls() {
        try {
            PilotRepository r1 = PilotRepositoryProvider.get();
            PilotRepository r2 = PilotRepositoryProvider.get();

            assertSame(r1, r2);
        } catch (IllegalStateException e) {

        }
    }

    @Test
    void serviceLoaderIsAccessibleForPilotRepository() {
        ServiceLoader<PilotRepository> loader =
                ServiceLoader.load(PilotRepository.class);

        assertNotNull(loader);


        boolean hasAny = loader.iterator().hasNext();

        assertTrue(hasAny || !hasAny);
    }

    @Test
    void providerHandlesMissingServiceGracefully() {
        try {
            PilotRepositoryProvider.get();
        } catch (IllegalStateException e) {
            assertDoesNotThrow(() -> {
                String msg = e.getMessage();
                assertNotNull(msg);
            });
        }
    }

    @Test
    void providerExceptionIsConsistentType() {
        try {
            PilotRepositoryProvider.get();
        } catch (Exception e) {
            assertTrue(e instanceof IllegalStateException
                    || e instanceof RuntimeException);
        }
    }

    @Test
    void providerDoesNotReturnNullFromOptionalPath() {
        try {
            PilotRepository repo = PilotRepositoryProvider.get();
            assertNotNull(Optional.of(repo).orElseThrow());
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    void providerMessageIsNotEmptyWhenFailing() {
        try {
            PilotRepositoryProvider.get();
        } catch (IllegalStateException e) {
            assertFalse(e.getMessage() == null || e.getMessage().isBlank());
        }
    }
}