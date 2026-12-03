package org.goplanit.tntp.converter.demands;

import java.util.logging.Logger;

import org.goplanit.tntp.converter.TntpReaderSettings;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsRead;
import org.goplanit.utils.settings.annotations.SettingsWrite;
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
 *   startTimeSinceMidnight: {value: 8, unit: HOUR}
 *   timePeriodDuration: {value: 30, unit: MINUTE}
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

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(TntpDemandsReaderYamlKeyedSettings.class.getCanonicalName());

  /** the start of the time period the demands are for, as the time since midnight */
  private DurationWithUnit startTimeSinceMidnight = DEFAULT_START_TIME_SINCE_MIDNIGHT;

  /** the length of the time period the demands are for */
  private DurationWithUnit timePeriodDuration = DEFAULT_TIME_PERIOD_DURATION;

  /** Constructor, without a trips file */
  protected TntpDemandsReaderYamlKeyedSettings() {
    super();
  }

  /** the default start of the time period the demands are for: 8:00 */
  public static final DurationWithUnit DEFAULT_START_TIME_SINCE_MIDNIGHT = DurationWithUnit.of(8, Unit.HOUR);

  /** the default length of the time period the demands are for: one hour */
  public static final DurationWithUnit DEFAULT_TIME_PERIOD_DURATION = DurationWithUnit.of(1, Unit.HOUR);

  /**
   * The start of the time period the demands are for, as the time since midnight
   *
   * @return the start
   */
  @SettingsRead(key = "startTimeSinceMidnight")
  public DurationWithUnit getStartTimeSinceMidnight() {
    return startTimeSinceMidnight;
  }

  /**
   * Set the start of the time period the demands are for, as the time since midnight
   *
   * @param startTimeSinceMidnight the start
   */
  @SettingsWrite(key = "startTimeSinceMidnight", level = SettingsKeyLevel.STANDARD,
      description = "The start of the time period the demands are for, as the time since midnight, by its value and "
          + "unit: HOUR, MINUTE, SECOND or MILLISECOND")
  public void setStartTimeSinceMidnight(DurationWithUnit startTimeSinceMidnight) {
    this.startTimeSinceMidnight = startTimeSinceMidnight;
  }

  /**
   * The length of the time period the demands are for
   *
   * @return the length
   */
  @SettingsRead(key = "timePeriodDuration")
  public DurationWithUnit getTimePeriodDuration() {
    return timePeriodDuration;
  }

  /**
   * Set the length of the time period the demands are for
   *
   * @param timePeriodDuration the length
   */
  @SettingsWrite(key = "timePeriodDuration", level = SettingsKeyLevel.STANDARD,
      description = "The length of the time period the demands are for, by its value and unit: HOUR, MINUTE, SECOND "
          + "or MILLISECOND")
  public void setTimePeriodDuration(DurationWithUnit timePeriodDuration) {
    this.timePeriodDuration = timePeriodDuration;
  }

  /**
   * Put every key back to its default, the trips file included
   */
  @Override
  public void reset() {
    super.reset();
    this.startTimeSinceMidnight = DEFAULT_START_TIME_SINCE_MIDNIGHT;
    this.timePeriodDuration = DEFAULT_TIME_PERIOD_DURATION;
  }

  /**
   * Log every key, the trips file included
   *
   * @param level indentation level to apply
   */
  @Override
  public void logSettings(int level) {
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("Start time of period", getStartTimeSinceMidnight(), level));
    LOGGER.info(LoggingUtils.settingsValue("Duration of time period", getTimePeriodDuration(), level));
  }
}
