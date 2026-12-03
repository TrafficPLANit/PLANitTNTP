package org.goplanit.tntp.converter.demands;

import java.util.logging.Logger;

import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.annotations.CoveredBySettingsKey;
import org.goplanit.utils.unit.DurationWithUnit;
import org.goplanit.utils.unit.TimeUnit;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsSection;

/**
 * Settings for the TNTP demands reader: every key of {@link TntpDemandsReaderYamlKeyedSettings}, and the methods for
 * code only, setting the trips file by its text and the time period's start and length by their value and unit apart
 * <p>
 * For example, the Chicago Sketch trips for one hour from 8:00, set in code:
 * </p>
 * <pre>
 * var settings = new TntpDemandsReaderSettings("ChicagoSketch_trips.tntp");
 * settings.setStartTimeSinceMidnight(8, Unit.HOUR);
 * settings.setTimePeriodDuration(1, Unit.HOUR);
 * </pre>
 * <p>
 * It exists so code can set what a settings file gives in the form code has at hand: a file as text, relative to the
 * working folder, and a period as a number and a unit. The trips file must be given, the period has a default.
 * </p>
 *
 * @author markr
 */
@SettingsSection(key = "demands", level = SettingsKeyLevel.STANDARD,
    description = "The settings of reading the demands")
public class TntpDemandsReaderSettings extends TntpDemandsReaderYamlKeyedSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(TntpDemandsReaderSettings.class.getCanonicalName());

  /** Validate settings
   *
   * @return true when valid, false otherwise
   */
  protected boolean validateSettings() {
    if(getInputSource()==null) {
      LOGGER.severe("TNTP demand file location is not provided, unable to create demands");
      return false;
    }
    if(getTimePeriodDuration()==null) {
      LOGGER.severe("TNTP time period duration not set, unable to create demands");
      return false;
    }
    if(getStartTimeSinceMidnight()==null) {
      LOGGER.severe("TNTP start time of period not set, unable to create demands");
      return false;
    }
    return true;
  }

  /** Constructor, without a trips file */
  public TntpDemandsReaderSettings() {
    super();
  }

  /**
   * Constructor
   *
   * @param demandFileLocation the trips file to read, a path relative to the working folder or a URL
   */
  public TntpDemandsReaderSettings(String demandFileLocation) {
    this();
    setDemandFileLocation(demandFileLocation);
  }

  /**
   * Constructor
   *
   * @param demandFileLocation the trips file to read, a path relative to the working folder or a URL
   * @param duration of the time period, in the unit
   * @param durationUnit of the duration
   */
  public TntpDemandsReaderSettings(
      final String demandFileLocation, final double duration, final TimeUnit durationUnit) {
    this(demandFileLocation);
    setTimePeriodDuration(duration, durationUnit);
  }

  /**
   * Set the trips file to read
   *
   * @param demandFileLocation the trips file, a path relative to the working folder or a URL
   */
  @CoveredBySettingsKey("inputSource")
  public void setDemandFileLocation(String demandFileLocation) {
    setInputSource(demandFileLocation);
  }

  /**
   * Set the length of the time period the demands are for
   *
   * @param duration of the time period, in the unit
   * @param durationUnit of the duration
   */
  @CoveredBySettingsKey("timePeriodDuration")
  public void setTimePeriodDuration(final Number duration, final TimeUnit durationUnit) {
    setTimePeriodDuration(DurationWithUnit.of(duration.doubleValue(), durationUnit));
  }

  /**
   * Set the start of the time period the demands are for, as the time since midnight
   *
   * @param startTime the time since midnight, in the unit
   * @param startTimeUnit of the start time
   */
  @CoveredBySettingsKey("startTimeSinceMidnight")
  public void setStartTimeSinceMidnight(final Number startTime, final TimeUnit startTimeUnit) {
    setStartTimeSinceMidnight(DurationWithUnit.of(startTime.doubleValue(), startTimeUnit));
  }

  /**
   * Log the header, then every key
   *
   * @param level indentation level to apply
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("TNTP Demands Reader Settings"));
    super.logSettings(level);
  }
}
