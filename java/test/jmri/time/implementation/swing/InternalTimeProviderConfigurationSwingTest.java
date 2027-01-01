package jmri.time.implementation.swing;

import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JTextField;

import jmri.InstanceManager;
import jmri.time.RateSetter;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.InternalTimeProvider;
import jmri.util.JUnitUtil;
import jmri.util.ThreadingUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for InternalTimeProviderConfigurationSwing.
 */
public class InternalTimeProviderConfigurationSwingTest {

    private TimeProviderManager manager;
    private InternalTimeProvider internal;
    private InternalTimeProviderConfigurationSwing swing;
    private List<String> messages;

    @Test
    public void testCreate() {
        assertNotNull(ThreadingUtil.runOnGUIwithReturn(() -> swing.getConfigPanel(new JPanel())));
        setText(swing._rate, "4");
        assertTrue(swing.validate(messages));

        TimeProvider tp = swing.createNewTimeProvider("IU2", "Yard");
        assertSame(tp, manager.getBySystemName("IU2"));
        assertSame(tp, manager.getByUserName("Yard"));
        assertEquals(4.0, tp.getRate().getRate());
        assertTrue(tp.isRunning());
    }

    @Test
    public void testUpdateStartOptions() {
        ZonedDateTime oldStart = internal.getStartTime();
        edit();
        ThreadingUtil.runOnGUI(() -> {
            swing._setStartRate.setSelected(true);
            swing._startRate.setText("8");
            swing._setStartTime.setSelected(true);
            swing._startTime.setText("06:30");
            swing._setStartRun.setSelected(true);
            swing._startRun.setSelectedItem("Stopped");
        });
        assertTrue(swing.validate(messages));
        swing.updateObject(internal);
        assertTrue(internal.isSetStartRate());
        assertEquals(8.0, internal.getStartRate());
        assertTrue(internal.isSetStartTime());
        assertEquals(oldStart.with(LocalTime.of(6, 30)), internal.getStartTime(), "same date and zone");
        assertTrue(internal.isSetStartRun());
        assertFalse(internal.getStartRun());
        assertEquals(1.0, internal.getRate().getRate(), "only the start rate is changed");
        assertTrue(internal.isRunning(), "only the state at startup is changed");
    }

    @Test
    public void testPanelShowsTheValues() {
        internal.setSetStartRate(false);
        internal.setStartRate(2.5);
        internal.setSetStartTime(true);
        internal.setStartTime(ZonedDateTime.now().with(LocalTime.of(7, 5)));
        internal.setSetStartRun(false);
        internal.setStartRun(false);
        edit();
        assertEquals("1", swing._rate.getText());
        assertFalse(swing._setStartRate.isSelected());
        assertEquals(2.5, Double.parseDouble(swing._startRate.getText()));
        assertTrue(swing._setStartTime.isSelected());
        assertEquals("7:05", swing._startTime.getText());
        assertFalse(swing._setStartRun.isSelected());
        assertEquals("Stopped", swing._startRun.getSelectedItem());
    }

    @Test
    public void testUpdateRate() {
        edit();
        setText(swing._rate, "4");
        swing.updateObject(internal);
        assertEquals(4.0, internal.getRate().getRate());
        assertEquals(1.0, internal.getStartRate(), "as the dialog shows");
    }

    @Test
    public void testStartTimeWithOneHourDigit() {
        edit();
        ThreadingUtil.runOnGUI(() -> swing._setStartTime.setSelected(true));
        setText(swing._startTime, "6:30");
        assertTrue(swing.validate(messages), messages.toString());
        swing.updateObject(internal);
        assertEquals(LocalTime.of(6, 30), internal.getStartTime().toLocalTime());
    }

    @Test
    public void testBadValues() {
        edit();
        for (String rate : new String[]{"0", "101", "abc", ""}) {
            setText(swing._rate, rate);
            assertOneError("The rate must be a number from 0.1 to 100", rate);
        }
        setText(swing._rate, "1");

        setText(swing._startRate, "abc");
        assertOneError("The rate must be a number from 0.1 to 100", "start rate");
        ThreadingUtil.runOnGUI(() -> swing._setStartRate.setSelected(false));
        assertTrue(swing.validate(messages), "start rate is not used");

        setText(swing._startTime, "25:00");
        assertTrue(swing.validate(messages), "start time is not used");
        ThreadingUtil.runOnGUI(() -> swing._setStartTime.setSelected(true));
        assertOneError("The time must have the format hh:mm", "start time");
    }

    @Test
    public void testOtherType() {
        TimeProvider main = manager.getTimeProvider();
        assertThrows(IllegalArgumentException.class, () -> swing.getConfigPanel(main, new JPanel()));
        assertThrows(IllegalArgumentException.class, () -> swing.updateObject(main));
    }

    private void assertOneError(String message, String value) {
        messages.clear();
        assertFalse(swing.validate(messages), value);
        assertEquals(List.of(message), messages, value);
        messages.clear();
    }

    private void edit() {
        ThreadingUtil.runOnGUI(() -> swing.getConfigPanel(internal, new JPanel()));
    }

    private void setText(JTextField field, String text) {
        ThreadingUtil.runOnGUI(() -> field.setText(text));
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.initTimeProviderManager();
        manager = InstanceManager.getDefault(TimeProviderManager.class);
        internal = (InternalTimeProvider) manager.getBySystemName(
                manager.makeSystemName(InternalTimeProvider.DEFAULT_NAME));
        swing = new InternalTimeProviderConfigurationSwing();
        messages = new ArrayList<>();
    }

    @AfterEach
    public void tearDown() {
        swing.dispose();
        JUnitUtil.tearDown();
    }

}
