package jmri.jmrit.beantable;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

import jmri.*;

import javax.annotation.Nonnull;
import javax.swing.*;

import jmri.time.TimeConsumer;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.swing.TimeProviderDialog;
import jmri.time.swing.TimeProviderSwingTools;

/**
 * TableDataModel for the Time Provider Table.
 *
 * Split from {@link TimeProviderTableAction}
 *
 * @author Bob Jacobsen Copyright (C) 2003
 * @author Steve Young Copyright (C) 2021
 */
public class TimeProviderTableDataModel extends BeanTableDataModel<TimeProvider> {

    public static final int RATECOL = BeanTableDataModel.NUMCOLUMN;
    public static final int STATUSCOL = RATECOL + 1;
    public static final int FOLLOWSCOL = STATUSCOL + 1;
    public static final int EDITCOL = FOLLOWSCOL + 1;
    private static final int COLUMNCOUNT = EDITCOL + 1;

    /**
     * Create a new Time Provider Table Data Model.
     * @param mgr Time provider manager to use in the model, default ClockManager always used.
     */
    public TimeProviderTableDataModel(Manager<TimeProvider> mgr){
        super();
        setManager(mgr);
    }

    /**
     * Constructor for use by preferences and messages system
     */
    public TimeProviderTableDataModel(){
        super();
        setManager(InstanceManager.getDefault(TimeProviderManager.class));
    }

    /** {@inheritDoc} */
    @Override
    public String getValue(String name) {
        TimeProvider clock = InstanceManager.getDefault(TimeProviderManager.class).getBySystemName(name);
        if (clock == null) {
            return "?";
        }
        ZonedDateTime time = clock.getTime();
        return time == null ? "" : time.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    /** {@inheritDoc} */
    @Override
    public Manager<TimeProvider> getManager() {
        return InstanceManager.getDefault(TimeProviderManager.class);
    }

    /** {@inheritDoc} */
    @Override
    public TimeProvider getBySystemName(@Nonnull String name) {
        return InstanceManager.getDefault(TimeProviderManager.class).getBySystemName(name);
    }

    /** {@inheritDoc} */
    @Override
    public TimeProvider getByUserName(@Nonnull String name) {
        return InstanceManager.getDefault(TimeProviderManager.class).getByUserName(name);
    }

    /** {@inheritDoc} */
    @Override
    protected String getMasterClassName() {
        return jmri.jmrit.beantable.TimeProviderTableAction.class.getName();
    }

    /** {@inheritDoc} */
    @Override
    public void clickOn(TimeProvider t) {
        // don't do anything on click; not used in this class, because
        // we override setValueAt
    }

    /** {@inheritDoc} */
    @Override
    public int getColumnCount() {
        return COLUMNCOUNT + getPropertyColumnCount();
    }

    /** {@inheritDoc} */
    @Override
    public Object getValueAt(int row, int col) {
        TimeProvider tp = getBySystemName(sysNameList.get(row));
        if (tp == null) {
            return super.getValueAt(row, col);
        }
        switch (col) {
            case DELETECOL:
                return isCellEditable(row, col) ? Bundle.getMessage("ButtonDelete") : "";
            case RATECOL:
                return tp.getRate().getRateString();
            case STATUSCOL:
                return getStatusText(tp);
            case FOLLOWSCOL:
                return getFollowsText(tp);
            case EDITCOL:
                return isCellEditable(row, col) ? Bundle.getMessage("ButtonEdit") : "";
            default:
                return super.getValueAt(row, col);
        }
    }

    private String getStatusText(TimeProvider tp) {
        switch (tp.getStatus()) {
            case RUNNING:
                return Bundle.getMessage("TimeProviderRunning");
            case STOPPED:
                return Bundle.getMessage("TimeProviderStopped");
            default:
                return Bundle.getMessage("TimeProviderError");
        }
    }

    private String getFollowsText(TimeProvider tp) {
        TimeProvider followed = tp instanceof TimeConsumer ? ((TimeConsumer) tp).getFollowedTimeProvider() : null;
        return followed == null ? "-" : followed.getDisplayName();
    }

    /** {@inheritDoc} */
    @Override
    public void setValueAt(Object value, int row, int col) {
        if (col == EDITCOL) {
            TimeProvider tp = getBySystemName(sysNameList.get(row));
            SwingUtilities.invokeLater(() -> new TimeProviderDialog(null, tp).setVisible(true));
        } else {
            super.setValueAt(value, row, col);
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean isCellEditable(int row, int col) {
        TimeProvider tp = getBySystemName(sysNameList.get(row));
        switch (col) {
            case VALUECOL:
            case RATECOL:
            case STATUSCOL:
            case FOLLOWSCOL:
                return false;
            case DELETECOL:
                return !InstanceManager.getDefault(TimeProviderManager.class).isPermanent(tp);
            case EDITCOL:
                return TimeProviderSwingTools.getConfiguratorForClass(tp.getClass()) != null;
            default:
                return super.isCellEditable(row, col);
        }
    }

    /** {@inheritDoc} */
    @Override
    public String getColumnName(int col) {
        switch (col) {
            case VALUECOL:
                return Bundle.getMessage("TimeProviderColTime");
            case RATECOL:
                return Bundle.getMessage("TimeProviderColRate");
            case STATUSCOL:
                return Bundle.getMessage("TimeProviderColStatus");
            case FOLLOWSCOL:
                return Bundle.getMessage("TimeProviderColFollows");
            case EDITCOL:
                return Bundle.getMessage("ButtonEdit");
            default:
                return super.getColumnName(col);
        }
    }

    /** {@inheritDoc} */
    @Override
    public Class<?> getColumnClass(int col) {
        switch (col) {
            case VALUECOL:
            case RATECOL:
            case STATUSCOL:
            case FOLLOWSCOL:
                return String.class;
            case EDITCOL:
                return JButton.class;
            default:
                return super.getColumnClass(col);
        }
    }

    /** {@inheritDoc} */
    @Override
    public int getPreferredWidth(int col) {
        switch (col) {
            case RATECOL:
            case STATUSCOL:
            case EDITCOL:
                return new JTextField(7).getPreferredSize().width;
            case FOLLOWSCOL:
                return new JTextField(15).getPreferredSize().width;
            default:
                return super.getPreferredWidth(col);
        }
    }

    /** {@inheritDoc} */
    @Override
    public void configValueColumn(JTable table) {
        // value column isn't button, so config is null
    }

    /** {@inheritDoc} */
    @Override
    protected boolean matchPropertyName(java.beans.PropertyChangeEvent e) {
        // the table shows no seconds
        return !TimeProvider.PROPERTY_CHANGE_SECONDS.equals(e.getPropertyName())
                && !TimeProvider.PROPERTY_CHANGE_DATETIME.equals(e.getPropertyName());
    }

    /** {@inheritDoc} */
    @Override
    public JButton configureButton() {
        log.error("configureButton should not have been called");
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public String getCellToolTip(JTable table, int row, int col) {
        TimeProvider tp = getBySystemName(sysNameList.get(row));
        switch (col) {
            case VALUECOL:
                ZonedDateTime time = tp.getTime();
                return time == null ? null
                        : time.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM));
            case STATUSCOL:
                return tp.getMessage();
            default:
                return super.getCellToolTip(table, row, col);
        }
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TimeProviderTableDataModel.class);

}
