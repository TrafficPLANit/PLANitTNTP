package org.goplanit.tntp.converter.demands;

import org.goplanit.converter.demands.TimePeriodSettings;
import org.goplanit.tntp.converter.TntpReaderSettings;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsSection;
import org.goplanit.utils.unit.DurationWithUnit;
import org.goplanit.utils.unit.Unit;

/**
 * The TNTP demands reader settings a settings file can set: the trips file and the time period the demands are for
 * <p>
 * For example, the Chicago Sketch trips for half an hour from 8:00:
 * </p>
 * <pre>
 * planitTntpReaderSettings: 1
 * inputSource: ChicagoSketch_trips.tntp
 * demands:
 *   timePeriod:
 *     startTimeSinceMidnight: {value: 8, unit: HOUR}
 *     duration: {value: 30, unit: MINUTE}
 * </pre>
 * <p>
 * It holds every key of the demands reader, so the methods for code only, such as setting the trips file by its text
 * or the period by its value and unit apart, sit on {@link TntpDemandsReaderSettings}, which extends this class. TNTP
 * has no time periods, so the demands read are given the one these settings name.
 * </p>
 *
 * @author markr
 */
public abstract class TntpDemandsReaderYamlKeyedSettings extends TntpReaderSettings {

  /** the time period the demands are for, 8:00 for one hour by default */
  private final TimePeriodSettings timePeriodSettings =
      new TimePeriodSettings(DEFAULT_START_TIME_SINCE_MIDNIGHT, DEFAULT_TIME_PERIOD_DURATION);

  /** Constructor, without a trips file */
  protected TntpDemandsReaderYamlKeyedSettings() {
    super();
  }

  /** the default start of the time period the demands are for: 8:00 */
  public static final DurationWithUnit DEFAULT_START_TIME_SINCE_MIDNIGHT = DurationWithUnit.of(8, Unit.HOUR);

  /** the default length of the time period the demands are for: one hour */
  public static final DurationWithUnit DEFAULT_TIME_PERIOD_DURATION = DurationWithUnit.of(1, Unit.HOUR);

  /**
   * The time period the demands are for: its start, as the time since midnight, and its length
   *
   * @return the settings of the time period
   */
  @SettingsSection(key = "timePeriod", level = SettingsKeyLevel.STANDARD,
      description = "The time period the demands are for")
  public TimePeriodSettings getTimePeriodSettings() {
    return timePeriodSettings;
  }

  /**
   * Put every key back to its default, the trips file and the time period included
   */
  @Override
  public void reset() {
    super.reset();
    timePeriodSettings.reset();
  }

  /**
   * Log every key, the trips file and the time period included
   *
   * @param level indentation level to apply
   */
  @Override
  public void logSettings(int level) {
    super.logSettings(level);
    timePeriodSettings.logSettings(level);
  }
}
