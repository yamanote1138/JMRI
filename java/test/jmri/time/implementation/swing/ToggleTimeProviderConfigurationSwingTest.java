package jmri.time.implementation.swing;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import jmri.InstanceManager;
import jmri.swing.NamedBeanComboBox;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.ComputerTimeProvider;
import jmri.time.implementation.InternalTimeProvider;
import jmri.time.implementation.SelectTimeProvider;
import jmri.time.implementation.ToggleTimeProvider;
import jmri.util.JUnitUtil;
import jmri.util.ThreadingUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ToggleTimeProviderConfigurationSwing.
 */
public class ToggleTimeProviderConfigurationSwingTest {

    private TimeProviderManager manager;
    private InternalTimeProvider internal;
    private TimeProvider computer;
    private ToggleTimeProviderConfigurationSwing swing;
    private List<String> messages;

    @Test
    public void testCreate() {
        assertNotNull(ThreadingUtil.runOnGUIwithReturn(() -> swing.getConfigPanel(new JPanel())));
        assertTrue(swing._defaultActive.isSelected());
        select(swing._defaultBox, internal);
        select(swing._alternateBox, computer);
        ThreadingUtil.runOnGUI(() -> {
            swing._message.setText("Dinner break");
            swing._stopOld.setSelected(true);
            swing._restartStopped.setSelected(true);
        });
        assertTrue(swing.validate(messages));

        ToggleTimeProvider tp = (ToggleTimeProvider) swing.createNewTimeProvider("IUT1", "Dinner");
        assertSame(tp, manager.getBySystemName("IUT1"));
        assertSame(tp, manager.getByUserName("Dinner"));
        assertSame(internal, tp.getDefaultTimeProvider());
        assertSame(computer, tp.getAlternateTimeProvider());
        assertFalse(tp.isAlternateActive());
        assertEquals("Dinner break", tp.getAlternateMessage());
        assertTrue(tp.isStopOld());
        assertTrue(tp.isRestartStopped());
        assertSame(internal, tp.getFollowedTimeProvider());
    }

    @Test
    public void testPanelShowsTheValues() {
        ToggleTimeProvider tp = register();
        tp.setAlternateActive(true);
        tp.setAlternateMessage("Dinner break");
        tp.setRestartStopped(true);
        edit(tp);
        assertSame(internal, swing._defaultBox.getSelectedItem());
        assertSame(computer, swing._alternateBox.getSelectedItem());
        assertTrue(swing._alternateActive.isSelected());
        assertEquals("Dinner break", swing._message.getText());
        assertFalse(swing._stopOld.isSelected());
        assertTrue(swing._restartStopped.isSelected());
    }

    @Test
    public void testStartBreak() {
        ToggleTimeProvider tp = register();
        edit(tp);
        ThreadingUtil.runOnGUI(() -> {
            swing._stopOld.setSelected(true);
            swing._alternateActive.setSelected(true);
        });
        swing.updateObject(tp);
        assertSame(computer, tp.getFollowedTimeProvider());
        assertFalse(internal.isRunning(), "stopped");
    }

    @Test
    public void testEditDuringBreak() {
        InternalTimeProvider other = new InternalTimeProvider("IUOTHER").init();
        manager.register(other);
        other.start();
        ToggleTimeProvider tp = register();
        tp.setAlternateActive(true);
        tp.setStopOld(true);
        edit(tp);
        select(swing._defaultBox, other);
        swing.updateObject(tp);
        assertSame(other, tp.getDefaultTimeProvider());
        assertTrue(tp.isAlternateActive());
        assertSame(computer, tp.getFollowedTimeProvider());
        assertTrue(internal.isRunning());
        assertTrue(other.isRunning());
    }

    @Test
    public void testEmptyMessageIsNull() {
        ToggleTimeProvider tp = register();
        tp.setAlternateMessage("Dinner break");
        edit(tp);
        ThreadingUtil.runOnGUI(() -> swing._message.setText("  "));
        swing.updateObject(tp);
        assertNull(tp.getAlternateMessage());
    }

    @Test
    public void testRestartNeedsStop() {
        edit(register());
        assertFalse(swing._restartStopped.isEnabled());
        ThreadingUtil.runOnGUI(() -> swing._stopOld.setSelected(true));
        assertTrue(swing._restartStopped.isEnabled());
        ThreadingUtil.runOnGUI(() -> swing._stopOld.setSelected(false));
        assertFalse(swing._restartStopped.isEnabled());
    }

    @Test
    public void testLoopIsRefused() {
        ToggleTimeProvider tp = register();
        SelectTimeProvider select = new SelectTimeProvider("IUS1", tp).init();
        manager.register(select);
        edit(tp);
        select(swing._alternateBox, select);
        assertFalse(swing.validate(messages));
        assertEquals(1, messages.size(), messages.toString());
    }

    @Test
    public void testOtherType() {
        assertThrows(IllegalArgumentException.class, () -> swing.getConfigPanel(computer, new JPanel()));
        assertThrows(IllegalArgumentException.class, () -> swing.updateObject(computer));
    }

    private ToggleTimeProvider register() {
        ToggleTimeProvider tp = new ToggleTimeProvider("IUT1", internal, computer).init();
        manager.register(tp);
        return tp;
    }

    private void edit(TimeProvider tp) {
        ThreadingUtil.runOnGUI(() -> swing.getConfigPanel(tp, new JPanel()));
    }

    private void select(NamedBeanComboBox<TimeProvider> box, TimeProvider tp) {
        ThreadingUtil.runOnGUI(() -> box.setSelectedItem(tp));
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.initTimeProviderManager();
        manager = InstanceManager.getDefault(TimeProviderManager.class);
        internal = (InternalTimeProvider) manager.getBySystemName(
                manager.makeSystemName(InternalTimeProvider.DEFAULT_NAME));
        computer = manager.getBySystemName(manager.makeSystemName(ComputerTimeProvider.DEFAULT_NAME));
        swing = new ToggleTimeProviderConfigurationSwing();
        messages = new ArrayList<>();
    }

    @AfterEach
    public void tearDown() {
        swing.dispose();
        JUnitUtil.tearDown();
    }

}
