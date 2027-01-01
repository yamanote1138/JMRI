package jmri.time.implementation.swing;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.text.ParseException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.annotation.CheckForNull;
import javax.annotation.Nonnull;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import jmri.InstanceManager;
import jmri.time.Rate;
import jmri.time.RateSetter;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.InternalTimeProvider;
import jmri.time.swing.AbstractTimeProviderConfigurator;
import jmri.util.IntlUtilities;

/**
 * Configures an InternalTimeProvider object with a Swing JPanel.
 *
 * @since 5.19.2
 */
public class InternalTimeProviderConfigurationSwing extends AbstractTimeProviderConfigurator {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm");

    private Rate _currentRate;
    JTextField _rate;
    JCheckBox _setStartRate;
    JTextField _startRate;
    JCheckBox _setStartTime;
    JTextField _startTime;
    JCheckBox _setStartRun;
    JComboBox<String> _startRun;

    /** {@inheritDoc} */
    @Override
    protected void createPanel(@CheckForNull TimeProvider timeProvider, @Nonnull JPanel buttonPanel) {
        if ((timeProvider != null) && !(timeProvider instanceof InternalTimeProvider)) {
            throw new IllegalArgumentException("timeProvider must be an InternalTimeProvider but is a: "
                    + timeProvider.getClass().getName());
        }
        // a new one has the default values
        InternalTimeProvider internal = timeProvider != null
                ? (InternalTimeProvider) timeProvider : new InternalTimeProvider(getExampleSystemName());

        _currentRate = internal.getRate();
        _rate = new JTextField(IntlUtilities.valueOf(_currentRate.getRate()), 5);
        _setStartRate = new JCheckBox(Bundle.getMessage("InternalTimeProvider_SetStartRate"), internal.isSetStartRate());
        _startRate = new JTextField(IntlUtilities.valueOf(internal.getStartRate()), 5);
        _setStartTime = new JCheckBox(Bundle.getMessage("InternalTimeProvider_SetStartTime"), internal.isSetStartTime());
        _startTime = new JTextField(internal.getStartTime().format(TIME_FORMAT), 5);
        _setStartRun = new JCheckBox(Bundle.getMessage("InternalTimeProvider_SetStartRun"), internal.isSetStartRun());
        _startRun = new JComboBox<>();
        _startRun.addItem(Bundle.getMessage("InternalTimeProvider_Running"));
        _startRun.addItem(Bundle.getMessage("InternalTimeProvider_Stopped"));
        _startRun.setSelectedIndex(internal.getStartRun() ? 0 : 1);

        JLabel rateLabel = new JLabel(Bundle.getMessage("InternalTimeProvider_Rate"));
        rateLabel.setLabelFor(_rate);

        panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints constraint = new GridBagConstraints();
        constraint.anchor = GridBagConstraints.WEST;
        constraint.gridx = 0;
        constraint.gridy = 0;
        panel.add(rateLabel, constraint);
        constraint.gridy = 1;
        panel.add(_setStartRate, constraint);
        constraint.gridy = 2;
        panel.add(_setStartTime, constraint);
        constraint.gridy = 3;
        panel.add(_setStartRun, constraint);

        constraint.gridx = 1;
        constraint.gridy = 0;
        panel.add(_rate, constraint);
        constraint.gridy = 1;
        panel.add(_startRate, constraint);
        constraint.gridy = 2;
        panel.add(_startTime, constraint);
        constraint.gridy = 3;
        panel.add(_startRun, constraint);
    }

    /** {@inheritDoc} */
    @Override
    public boolean validate(@Nonnull List<String> errorMessages) {
        try {
            parseRate(_rate);
            if (_setStartRate.isSelected()) {
                parseRate(_startRate);
            }
        } catch (IllegalArgumentException ex) {
            errorMessages.add(ex.getMessage());
        }
        try {
            if (_setStartTime.isSelected()) {
                LocalTime.parse(_startTime.getText().trim(), TIME_FORMAT);
            }
        } catch (DateTimeParseException ex) {
            errorMessages.add(Bundle.getMessage("InternalTimeProvider_BadTime"));
        }
        return errorMessages.isEmpty();
    }

    private double parseRate(JTextField field) {
        try {
            double rate = IntlUtilities.doubleValue(field.getText());
            if (_currentRate.isRateInRange(rate)) {
                return rate;
            }
        } catch (ParseException ex) {
            log.debug("Not a number: {}", field.getText());
        }
        throw new IllegalArgumentException(Bundle.getMessage("InternalTimeProvider_BadRate",
                _currentRate.getMinimumRate(), _currentRate.getMaximumRate()));
    }

    /** {@inheritDoc} */
    @Override
    @Nonnull
    public TimeProvider createNewTimeProvider(@Nonnull String systemName, @CheckForNull String userName) {
        InternalTimeProvider timeProvider = new InternalTimeProvider(systemName, userName).init();
        updateObject(timeProvider);
        InstanceManager.getDefault(TimeProviderManager.class).register(timeProvider);
        timeProvider.start();
        return timeProvider;
    }

    /** {@inheritDoc} */
    @Override
    public void updateObject(@Nonnull TimeProvider timeProvider) {
        if (!(timeProvider instanceof InternalTimeProvider)) {
            throw new IllegalArgumentException("timeProvider must be an InternalTimeProvider but is a: "
                    + timeProvider.getClass().getName());
        }
        InternalTimeProvider internal = (InternalTimeProvider) timeProvider;
        ((RateSetter) internal.getRate()).setRate(parseRate(_rate));
        internal.setSetStartRate(_setStartRate.isSelected());
        if (_setStartRate.isSelected()) {
            internal.setStartRate(parseRate(_startRate));
        }
        internal.setSetStartTime(_setStartTime.isSelected());
        if (_setStartTime.isSelected()) {
            internal.setStartTime(internal.getStartTime().with(
                    LocalTime.parse(_startTime.getText().trim(), TIME_FORMAT)));
        }
        internal.setSetStartRun(_setStartRun.isSelected());
        internal.setStartRun(_startRun.getSelectedIndex() == 0);
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return Bundle.getMessage("InternalTimeProvider_Name");
    }

    private static final org.slf4j.Logger log
            = org.slf4j.LoggerFactory.getLogger(InternalTimeProviderConfigurationSwing.class);

}
