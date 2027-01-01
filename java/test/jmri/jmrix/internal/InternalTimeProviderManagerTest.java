package jmri.jmrix.internal;

import java.beans.PropertyVetoException;
import java.util.List;

import jmri.InstanceManager;
import jmri.Manager;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.ComputerTimeProvider;
import jmri.time.implementation.InternalTimeProvider;
import jmri.time.implementation.SelectTimeProvider;
import jmri.util.JUnitUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the InternalTimeProviderManager class.
 */
public class InternalTimeProviderManagerTest {

    private TimeProviderManager manager;
    private TimeProvider internal;

    @Test
    public void testInternalClockCannotBeDeleted() {
        for (String property : new String[]{Manager.PROPERTY_CAN_DELETE, Manager.PROPERTY_DO_DELETE}) {
            PropertyVetoException ex = assertThrows(PropertyVetoException.class,
                    () -> manager.deleteBean(internal, property), property);
            assertEquals(Manager.PROPERTY_DO_NOT_DELETE, ex.getPropertyChangeEvent().getPropertyName(), property);
        }
        assertSame(internal, manager.getBySystemName(internal.getSystemName()), "still registered");
    }

    @Test
    public void testInternalClockCannotBeDeregistered() {
        assertThrows(IllegalArgumentException.class, () -> manager.deregister(internal));
        assertSame(internal, manager.getBySystemName(internal.getSystemName()), "still registered");
    }

    @Test
    public void testOtherClockCanBeDeleted() throws PropertyVetoException {
        TimeProvider other = new InternalTimeProvider("IUTESTOTHER").init();
        manager.register(other);
        manager.deleteBean(other, Manager.PROPERTY_DO_DELETE);
        assertNull(manager.getBySystemName("IUTESTOTHER"), "deleted");
    }

    @Test
    public void testMainCannotBeDeleted() {
        assertCannotBeDeleted(manager.getTimeProvider());
    }

    @Test
    public void testDeleteMessage() {
        PropertyVetoException ex = assertThrows(PropertyVetoException.class,
                () -> manager.deleteBean(manager.getTimeProvider(), Manager.PROPERTY_CAN_DELETE));
        assertEquals("The main time provider can't be deleted", ex.getMessage());
    }

    @Test
    public void testFollowedCannotBeDeleted() {
        TimeProvider other = new InternalTimeProvider("IUTESTOTHER").init();
        manager.register(other);
        TimeProvider consumer = new SelectTimeProvider("IUS1", other).init();
        manager.register(consumer);
        for (Exception ex : assertCannotBeDeleted(other)) {
            assertTrue(ex.getMessage().contains(consumer.getDisplayName()), ex.getMessage());
        }
    }

    @Test
    public void testConsumerCanBeDeleted() throws PropertyVetoException {
        TimeProvider consumer = new SelectTimeProvider("IUS1", null).init();
        manager.register(consumer);
        manager.deleteBean(consumer, Manager.PROPERTY_DO_DELETE);
        assertNull(manager.getBySystemName("IUS1"), "deleted");
    }

    @Test
    public void testComputerTimeProviderCantBeDeleted() {
        // nothing follows it
        for (Exception ex : assertCannotBeDeleted(computer())) {
            assertTrue(ex.getMessage().startsWith("The computer time provider can't be de"), ex.getMessage());
        }
    }

    @Test
    public void testIsPermanent() {
        assertTrue(manager.isPermanent(internal), "internal");
        assertTrue(manager.isPermanent(manager.getTimeProvider()), "main");
        assertTrue(manager.isPermanent(computer()), "computer");

        TimeProvider other = new SelectTimeProvider("IUS1", null).init();
        manager.register(other);
        assertFalse(manager.isPermanent(other), "made by the user");
    }

    private TimeProvider computer() {
        return manager.getBySystemName(manager.makeSystemName(ComputerTimeProvider.DEFAULT_NAME));
    }

    private List<Exception> assertCannotBeDeleted(TimeProvider tp) {
        PropertyVetoException veto = assertThrows(PropertyVetoException.class,
                () -> manager.deleteBean(tp, Manager.PROPERTY_CAN_DELETE));
        assertEquals(Manager.PROPERTY_DO_NOT_DELETE, veto.getPropertyChangeEvent().getPropertyName());
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> manager.deregister(tp));
        assertSame(tp, manager.getBySystemName(tp.getSystemName()), "still registered");
        return List.of(veto, refused);
    }

    @BeforeEach
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.initTimeProviderManager();
        manager = InstanceManager.getDefault(TimeProviderManager.class);
        internal = manager.getBySystemName(manager.makeSystemName(InternalTimeProvider.DEFAULT_NAME));
        assertNotNull(internal);
    }

    @AfterEach
    public void tearDown() {
        JUnitUtil.tearDown();
    }

}
