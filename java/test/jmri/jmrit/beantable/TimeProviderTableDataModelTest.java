package jmri.jmrit.beantable;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JButton;

import jmri.*;
import jmri.util.JUnitUtil;

import org.junit.jupiter.api.*;
import org.junit.Assert;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import jmri.time.LccLikeTimeProviderScaffold;

import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.SelectTimeProvider;
import jmri.time.implementation.ToggleTimeProvider;

/**
 *
 * @author Steve Young       (C) 2021 (MemoryTableDataModelTest)
 * @author Daniel Bergqvist  (C) 2025
 */
public class TimeProviderTableDataModelTest extends AbstractBeanTableDataModelBase<TimeProvider>{

    @Test
    public void testCTor() {
        Assert.assertNotNull("exists",t);
    }

    @Test
    public void testPrefsCTor() {
        Assert.assertNotNull("exists",new TimeProviderTableDataModel());
    }

    @Override
    public int getModelColumnCount(){
        return 9;
    }

    @Test
    @Override
    public void testGetBaseColumnNames() {
        assertEquals("Column0 - Bean toString",Bundle.getMessage("ColumnSystemName"), t.getColumnName(0));
        assertEquals("Column1 - UserName",Bundle.getMessage("ColumnUserName"), t.getColumnName(1));
        assertEquals("Column2 - Bean value","Time", t.getColumnName(2));
        assertEquals("Column3 - User Comment",Bundle.getMessage("ColumnComment"), t.getColumnName(3));
        assertEquals("Column4 - Delete button","", t.getColumnName(4));
        assertEquals("Rate", t.getColumnName(TimeProviderTableDataModel.RATECOL));
        assertEquals("Status", t.getColumnName(TimeProviderTableDataModel.STATUSCOL));
        assertEquals("Follows", t.getColumnName(TimeProviderTableDataModel.FOLLOWSCOL));
        assertEquals("Edit", t.getColumnName(TimeProviderTableDataModel.EDITCOL));
    }

    @Test
    @Override
    public void testGetRowCount(){
        // The rows are "IUInternalTimeProvider", "IUMainTimeProvider" and "IUSystemClock"
        assertEquals("0 Rows when model created",3, t.getRowCount());
        createBean();   // No bean is created by this method
        assertEquals("1 Row when NamedBean created",3, t.getRowCount());
    }

    @Test
    public void testTimeAndRate() {
        LccLikeTimeProviderScaffold lcc = addLcc();
        int row = row("IULcc");
        assertEquals("00:00", t.getValueAt(row, BeanTableDataModel.VALUECOL));
        assertEquals(lcc.getTime().format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)),
                t.getCellToolTip(null, row, BeanTableDataModel.VALUECOL));
        assertEquals("1.00:1", t.getValueAt(row, TimeProviderTableDataModel.RATECOL));
        assertFalse(t.isCellEditable(row, BeanTableDataModel.VALUECOL));
        assertFalse(t.isCellEditable(row, TimeProviderTableDataModel.RATECOL));
    }

    @Test
    public void testLateReply() {
        LccLikeTimeProviderScaffold lcc = addLcc();
        int[] updates = {0};
        t.addTableModelListener(e -> updates[0]++);
        lcc.setTime(LocalTime.of(6, 30));
        assertEquals("00:00", t.getValueAt(row("IULcc"), BeanTableDataModel.VALUECOL));
        assertEquals(0, updates[0]);
        lcc.receive();
        assertEquals("06:30", t.getValueAt(row("IULcc"), BeanTableDataModel.VALUECOL));
        assertEquals("one update for the minute", 1, updates[0]);
    }

    @Test
    public void testStatus() {
        LccLikeTimeProviderScaffold lcc = addLcc();
        int row = row("IULcc");
        assertEquals("Running", t.getValueAt(row, TimeProviderTableDataModel.STATUSCOL));
        lcc.stop();
        lcc.receive();
        assertEquals("Stopped", t.getValueAt(row, TimeProviderTableDataModel.STATUSCOL));
        lcc.setError("No network");
        assertEquals("Error", t.getValueAt(row, TimeProviderTableDataModel.STATUSCOL));
        assertEquals("No network", t.getCellToolTip(null, row, TimeProviderTableDataModel.STATUSCOL));
    }

    @Test
    public void testFollows() {
        SelectTimeProvider main = (SelectTimeProvider) t.getBySystemName("IUMainTimeProvider");
        assertEquals(main.getFollowedTimeProvider().getDisplayName(), follows("IUMainTimeProvider"));
        assertEquals("-", follows("IUInternalTimeProvider"));
        assertEquals("-", follows("IUSystemClock"));
    }

    @Test
    public void testChainEventUpdatesRow() {
        SelectTimeProvider main = (SelectTimeProvider) t.getBySystemName("IUMainTimeProvider");
        ToggleTimeProvider toggle = new ToggleTimeProvider("IUToggle",
                main.getFollowedTimeProvider(), t.getBySystemName("IUSystemClock")).init();
        ((TimeProviderManager) t.getManager()).register(toggle);
        main.setFollowedTimeProvider(toggle);
        Set<Integer> rows = new HashSet<>();
        t.addTableModelListener(e -> rows.add(e.getFirstRow()));
        toggle.setAlternateActive(true);
        assertTrue(rows.contains(row("IUMainTimeProvider")));
    }

    @Test
    public void testButtons() {
        SelectTimeProvider select = new SelectTimeProvider("IUSelect", null).init();
        ((TimeProviderManager) t.getManager()).register(select);
        for (String name : new String[]{"IUMainTimeProvider", "IUInternalTimeProvider", "IUSystemClock"}) {
            checkButton(name, BeanTableDataModel.DELETECOL, "");
        }
        checkButton("IUSelect", BeanTableDataModel.DELETECOL, "Delete");
        checkButton("IUMainTimeProvider", TimeProviderTableDataModel.EDITCOL, "Edit");
        checkButton("IUInternalTimeProvider", TimeProviderTableDataModel.EDITCOL, "Edit");
        checkButton("IUSelect", TimeProviderTableDataModel.EDITCOL, "Edit");
        checkButton("IUSystemClock", TimeProviderTableDataModel.EDITCOL, "");
    }

    @Test
    public void testColumnClassAndWidth() {
        assertEquals(JButton.class, t.getColumnClass(TimeProviderTableDataModel.EDITCOL));
        assertEquals(String.class, t.getColumnClass(TimeProviderTableDataModel.STATUSCOL));
        for (int col = 0; col < t.getColumnCount(); col++) {
            assertTrue(t.getPreferredWidth(col) > 0);
        }
    }

    private LccLikeTimeProviderScaffold addLcc() {
        LccLikeTimeProviderScaffold lcc = new LccLikeTimeProviderScaffold("IULcc");
        ((TimeProviderManager) t.getManager()).register(lcc);
        return lcc;
    }

    private int row(String systemName) {
        for (int row = 0; row < t.getRowCount(); row++) {
            if (t.getBySystemName(systemName) == t.getValueAt(row, BeanTableDataModel.SYSNAMECOL)) {
                return row;
            }
        }
        throw new IllegalArgumentException(systemName);
    }

    private Object follows(String systemName) {
        return t.getValueAt(row(systemName), TimeProviderTableDataModel.FOLLOWSCOL);
    }

    private void checkButton(String systemName, int col, String text) {
        assertEquals(systemName, text, t.getValueAt(row(systemName), col));
        assertEquals(systemName, !text.isEmpty(), t.isCellEditable(row(systemName), col));
    }

    @BeforeEach
    @Override
    public void setUp() {
        JUnitUtil.setUp();
        JUnitUtil.resetInstanceManager();
        t = new TimeProviderTableDataModel(InstanceManager.getDefault(TimeProviderManager.class));
    }

    /**
     * Create a NamedBean to use in the Table.
     * This method does not create a bean, it returns an existing bean.
     * @return the NamedBean.
     */
    @Override
    protected NamedBean createBean() {
        Manager<?> mgr = t.getManager();
        Assert.assertNotNull("Table Bean Manager exists",mgr);
        NamedBean b = mgr.getNamedBeanSet().first();
        Assert.assertNotNull("Bean exists", b);
        return b;
    }

    @AfterEach
    @Override
    public void tearDown() {
        if (t!=null){
            t.dispose();
        }
        t = null;
        JUnitUtil.tearDown();
    }

}
