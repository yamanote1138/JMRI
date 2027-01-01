package jmri.time.implementation.swing;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import jmri.InstanceManager;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.ComputerTimeProvider;
import jmri.time.implementation.InternalTimeProvider;
import jmri.time.implementation.SelectTimeProvider;
import jmri.util.JUnitUtil;
import jmri.util.ThreadingUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SelectTimeProviderConfigurationSwing.
 */
public class SelectTimeProviderConfigurationSwingTest {

    private TimeProviderManager manager;
    private TimeProvider internal;
    private TimeProvider computer;
    private SelectTimeProviderConfigurationSwing swing;
    private List<String> messages;

    @Test
    public void testCreate() {
        assertNotNull(ThreadingUtil.runOnGUIwithReturn(() -> swing.getConfigPanel(new JPanel())));
        assertSame(manager.getTimeProvider(), swing._followsBox.getSelectedItem(), "main is the default");
        select(computer);
        assertTrue(swing.validate(messages));

        TimeProvider tp = swing.createNewTimeProvider("IUS1", "Hall");
        assertSame(tp, manager.getBySystemName("IUS1"));
        assertSame(tp, manager.getByUserName("Hall"));
        assertSame(computer, ((SelectTimeProvider) tp).getFollowedTimeProvider());
    }

    @Test
    public void testUpdate() {
        SelectTimeProvider tp = register(computer);
        edit(tp);
        assertSame(computer, swing._followsBox.getSelectedItem());
        select(internal);
        assertTrue(swing.validate(messages));
        swing.updateObject(tp);
        assertSame(internal, tp.getFollowedTimeProvider());
    }

    @Test
    public void testLoopIsRefused() {
        TimeProvider main = manager.getTimeProvider();
        SelectTimeProvider tp = register(main);
        edit(main);
        select(tp);
        assertFalse(swing.validate(messages));
        assertEquals(1, messages.size(), messages.toString());
        assertSame(internal, ((SelectTimeProvider) main).getFollowedTimeProvider());
    }

    @Test
    public void testOtherType() {
        assertThrows(IllegalArgumentException.class, () -> swing.getConfigPanel(computer, new JPanel()));
        assertThrows(IllegalArgumentException.class, () -> swing.updateObject(computer));
    }

    private SelectTimeProvider register(TimeProvider followed) {
        SelectTimeProvider tp = new SelectTimeProvider("IUS1", followed).init();
        manager.register(tp);
        return tp;
    }

    private void edit(TimeProvider tp) {
        ThreadingUtil.runOnGUI(() -> swing.getConfigPanel(tp, new JPanel()));
    }

    private void select(TimeProvider tp) {
        ThreadingUtil.runOnGUI(() -> swing._followsBox.setSelectedItem(tp));
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.initTimeProviderManager();
        manager = InstanceManager.getDefault(TimeProviderManager.class);
        internal = manager.getBySystemName(manager.makeSystemName(InternalTimeProvider.DEFAULT_NAME));
        computer = manager.getBySystemName(manager.makeSystemName(ComputerTimeProvider.DEFAULT_NAME));
        swing = new SelectTimeProviderConfigurationSwing();
        messages = new ArrayList<>();
    }

    @AfterEach
    public void tearDown() {
        swing.dispose();
        JUnitUtil.tearDown();
    }

}
