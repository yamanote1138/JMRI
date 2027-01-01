package jmri.time.implementation;

import java.util.HashSet;
import java.util.ServiceLoader;
import java.util.Set;

import jmri.time.TimeProvider;
import jmri.time.TimeProviderFactory;
import jmri.time.swing.TimeProviderSwingTools;
import jmri.util.JUnitUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DefaultTimeProviderFactory.
 */
public class DefaultTimeProviderFactoryTest {

    @Test
    public void testServiceLoader() {
        Set<Class<? extends TimeProvider>> classes = new HashSet<>();
        for (TimeProviderFactory factory : ServiceLoader.load(TimeProviderFactory.class)) {
            factory.init();
            factory.getClasses().forEach(entry -> classes.add(entry.getValue()));
        }
        assertEquals(Set.of(InternalTimeProvider.class, SelectTimeProvider.class, ToggleTimeProvider.class), classes);
        for (Class<? extends TimeProvider> clazz : classes) {
            assertNotNull(TimeProviderSwingTools.getConfiguratorForClass(clazz), clazz.getName());
        }
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
    }

    @AfterEach
    public void tearDown() {
        JUnitUtil.tearDown();
    }

}
