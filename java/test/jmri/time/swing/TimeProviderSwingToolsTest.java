package jmri.time.swing;

import jmri.time.implementation.ComputerTimeProvider;
import jmri.time.implementation.ToggleTimeProvider;
import jmri.util.JUnitAppender;
import jmri.util.JUnitUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for TimeProviderSwingTools.
 */
public class TimeProviderSwingToolsTest {

    @Test
    public void testConfiguratorName() {
        assertEquals("jmri.time.implementation.swing.ToggleTimeProviderConfigurationSwing",
                TimeProviderSwingTools.configuratorNameForClass(ToggleTimeProvider.class));
    }

    @Test
    public void testTypeWithoutConfigurator() {
        assertNull(TimeProviderSwingTools.getConfiguratorForClass(ComputerTimeProvider.class));
        // it is normal that a type has no configurator
        JUnitAppender.verifyNoBacklog();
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
