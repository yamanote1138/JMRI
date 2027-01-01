package jmri.time.swing;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import jmri.InstanceManager;
import jmri.swing.NamedBeanComboBox;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.SelectTimeProvider;
import jmri.util.JUnitUtil;
import jmri.util.ThreadingUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AbstractTimeProviderConfigurator.
 */
public class AbstractTimeProviderConfiguratorTest {

    private TimeProviderManager manager;
    private TimeProvider main;
    private SelectTimeProvider select;
    private TestConfigurator configurator;
    private List<String> messages;

    @Test
    public void testSystemNames() {
        assertEquals("IU1", configurator.getExampleSystemName());
        assertTrue(configurator.getAutoSystemName().startsWith("IU:AUTO:"), configurator.getAutoSystemName());
        assertTrue(configurator.getManager().isValidSystemNameFormat(configurator.getAutoSystemName()));
    }

    @Test
    public void testBoxDoesNotHaveTheEditedTimeProvider() {
        NamedBeanComboBox<TimeProvider> box = createBox(select, main);
        assertSame(main, box.getSelectedItem());
        assertEquals(manager.getNamedBeanSet().size() - 1, box.getItemCount());
        for (int i = 0; i < box.getItemCount(); i++) {
            assertNotSame(select, box.getItemAt(i));
        }
    }

    @Test
    public void testNoSelectionIsMain() {
        assertSame(main, createBox(null, null).getSelectedItem());
    }

    @Test
    public void testLinkIsOk() {
        configurator.checkLink(select, main, messages);
        assertEquals(List.of(), messages);
    }

    @Test
    public void testNothingIsSelected() {
        configurator.checkLink(select, null, messages);
        assertEquals(List.of("Select a time provider"), messages);
    }

    @Test
    public void testLoop() {
        configurator.checkLink(main, select, messages);
        assertEquals(List.of("IUMainTimeProvider can't follow IUS1, because IUS1 follows IUMainTimeProvider"
                + " or can change to it"), messages);
    }

    @Test
    public void testNewTimeProviderHasNoLoop() {
        configurator.checkLink(null, select, messages);
        assertEquals(List.of(), messages);
    }

    @Test
    public void testDisposeRemovesListeners() {
        int before = manager.getPropertyChangeListeners("beans").length;
        createBox(null, null);
        assertEquals(before + 1, manager.getPropertyChangeListeners("beans").length);
        configurator.dispose();
        assertEquals(before, manager.getPropertyChangeListeners("beans").length);
    }

    private NamedBeanComboBox<TimeProvider> createBox(TimeProvider edited, TimeProvider selected) {
        return ThreadingUtil.runOnGUIwithReturn(() -> configurator.createTimeProviderBox(edited, selected));
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.initTimeProviderManager();
        manager = InstanceManager.getDefault(TimeProviderManager.class);
        main = manager.getTimeProvider();
        select = new SelectTimeProvider("IUS1", null).init();
        manager.register(select);
        configurator = new TestConfigurator();
        messages = new ArrayList<>();
    }

    @AfterEach
    public void tearDown() {
        configurator.dispose();
        JUnitUtil.tearDown();
    }

    private static class TestConfigurator extends AbstractTimeProviderConfigurator {

        @Override
        protected void createPanel(TimeProvider timeProvider, JPanel buttonPanel) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean validate(List<String> errorMessages) {
            throw new UnsupportedOperationException();
        }

        @Override
        public TimeProvider createNewTimeProvider(String systemName, String userName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void updateObject(TimeProvider timeProvider) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            return "Test";
        }
    }

}
