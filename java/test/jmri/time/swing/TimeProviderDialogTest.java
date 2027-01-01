package jmri.time.swing;

import java.util.HashSet;
import java.util.Set;

import jmri.InstanceManager;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.SelectTimeProvider;
import jmri.time.implementation.ToggleTimeProvider;
import jmri.util.JUnitUtil;
import jmri.util.ThreadingUtil;
import jmri.util.junit.annotations.DisabledIfHeadless;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for TimeProviderDialog.
 */
@DisabledIfHeadless
public class TimeProviderDialogTest {

    private TimeProviderManager manager;
    private Set<TimeProvider> before;
    private TimeProviderDialog dialog;

    @Test
    public void testAddAutomatic() {
        open(null);
        assertTrue(dialog._autoSystemName.isSelected());
        assertFalse(dialog._systemName.isEnabled());
        selectType("Toggle time provider");
        ThreadingUtil.runOnGUI(() -> dialog._userName.setText("Dinner"));
        clickOk();
        assertFalse(dialog.isDisplayable(), "closed");
        TimeProvider tp = getNew();
        assertInstanceOf(ToggleTimeProvider.class, tp);
        assertTrue(tp.getSystemName().startsWith("IU:AUTO:"), tp.getSystemName());
        assertEquals("Dinner", tp.getUserName());
    }

    @Test
    public void testAddWithName() {
        for (String name : new String[]{"T1", "IUT2"}) {
            open(null);
            setSystemName(name);
            clickOk();
        }
        assertNotNull(manager.getBySystemName("IUT1"));
        assertNotNull(manager.getBySystemName("IUT2"));
    }

    @Test
    public void testAutomaticIsKept() {
        open(null);
        setSystemName("T1");
        clickOk();
        open(null);
        assertFalse(dialog._autoSystemName.isSelected());
        assertTrue(dialog._systemName.isEnabled());
    }

    @Test
    public void testNamesInUse() {
        manager.getTimeProvider().setUserName("Main");
        open(null);
        setSystemName("");
        clickOkWithError("Enter a system name");
        setSystemName("IUSystemClock");
        clickOkWithError("The system name \"IUSystemClock\" is already in use");
        ThreadingUtil.runOnGUI(() -> dialog._userName.setText("Main"));
        clickOkWithError("The system name \"IUSystemClock\" is already in use"
                + "<br>The user name \"Main\" is already in use");
        assertEquals(before, manager.getNamedBeanSet());
        assertEquals("Main", manager.getTimeProvider().getUserName());
    }

    @Test
    public void testTypeChangeKeepsNames() {
        open(null);
        ThreadingUtil.runOnGUI(() -> dialog._userName.setText("Hall"));
        selectType("Select time provider");
        clickOk();
        assertInstanceOf(SelectTimeProvider.class, getNew());
        assertEquals("Hall", getNew().getUserName());
    }

    @Test
    public void testCancel() {
        open(null);
        ThreadingUtil.runOnGUI(() -> dialog._cancel.doClick());
        assertFalse(dialog.isDisplayable(), "closed");
        assertEquals(before, manager.getNamedBeanSet());
    }

    @Test
    public void testEdit() {
        TimeProvider main = manager.getTimeProvider();
        main.setUserName("Main");
        open(main);
        assertEquals("Edit Time Provider Main", dialog.getTitle());
        assertEquals("IUMainTimeProvider", dialog._systemName.getText());
        assertFalse(dialog._systemName.isEnabled());
        assertEquals("Main", dialog._userName.getText());
        clickOk();
        assertEquals("Main", main.getUserName(), "its own name is not in use");

        open(main);
        ThreadingUtil.runOnGUI(() -> dialog._userName.setText(""));
        clickOk();
        assertNull(main.getUserName());
        assertEquals(before, manager.getNamedBeanSet());
    }

    private void open(TimeProvider edited) {
        dialog = ThreadingUtil.runOnGUIwithReturn(() -> new TimeProviderDialog(null, edited));
    }

    private void selectType(String name) {
        ThreadingUtil.runOnGUI(() -> {
            for (int i = 0; i < dialog._typeBox.getItemCount(); i++) {
                if (dialog._typeBox.getItemAt(i).toString().equals(name)) {
                    dialog._typeBox.setSelectedIndex(i);
                }
            }
        });
        assertEquals(name, dialog._typeBox.getSelectedItem().toString());
    }

    private void setSystemName(String name) {
        ThreadingUtil.runOnGUI(() -> {
            dialog._autoSystemName.setSelected(false);
            dialog._systemName.setText(name);
        });
    }

    private void clickOk() {
        ThreadingUtil.runOnGUI(() -> dialog._ok.doClick());
    }

    private void clickOkWithError(String message) {
        clickOk();
        assertTrue(dialog.isDisplayable(), "still open");
        assertEquals("<html>" + message, dialog._errors.getText());
    }

    private TimeProvider getNew() {
        Set<TimeProvider> after = new HashSet<>(manager.getNamedBeanSet());
        after.removeAll(before);
        assertEquals(1, after.size());
        return after.iterator().next();
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.initDefaultUserMessagePreferences();
        JUnitUtil.initTimeProviderManager();
        manager = InstanceManager.getDefault(TimeProviderManager.class);
        before = new HashSet<>(manager.getNamedBeanSet());
    }

    @AfterEach
    public void tearDown() {
        if (dialog != null) {
            JUnitUtil.dispose(dialog);
        }
        JUnitUtil.tearDown();
    }

}
