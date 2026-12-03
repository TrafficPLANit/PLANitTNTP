package org.goplanit.tntp.converter.zoning;

import org.goplanit.tntp.converter.TntpReaderSettings;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.annotations.CoveredBySettingsKey;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsSection;

import java.util.logging.Logger;

/**
 * Settings for the TNTP zoning reader: the network file whose header gives the zones, its input source
 * <p>
 * For example, the zones of the Chicago Sketch network:
 * </p>
 * <pre>
 * planitTntpReaderSettings: 1
 * inputSource: ChicagoSketch_net.tntp
 * </pre>
 * <p>
 * It exists to give the zoning reader the one key it has, the network file, which the network reader reads too, so one
 * file naming it can serve both. Code can set the file by its text through {@link #setNetworkFileLocation(String)}.
 * </p>
 *
 * @author markr
 */
@SettingsSection(key = "zoning", level = SettingsKeyLevel.STANDARD, description = "The settings of reading the zoning")
public class TntpZoningReaderSettings extends TntpReaderSettings {

  private static final Logger LOGGER = Logger.getLogger(TntpZoningReaderSettings.class.getCanonicalName());

  /** Constructor, without a network file */
  public TntpZoningReaderSettings() {
    super();
  }

  /**
   * Constructor
   *
   * @param networkFileLocation the network file to read the zones from, a path relative to the working folder or a URL
   */
  public TntpZoningReaderSettings(String networkFileLocation) {
    this();
    setNetworkFileLocation(networkFileLocation);
  }

  /**
   * Set the network file to read the zones from
   *
   * @param networkFileLocation the network file, a path relative to the working folder or a URL
   */
  @CoveredBySettingsKey("inputSource")
  public void setNetworkFileLocation(String networkFileLocation) {
    setInputSource(networkFileLocation);
  }

  /**
   * Log the header, then the network file
   *
   * @param level indentation level to apply
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("TNTP Zoning Reader Settings"));
    super.logSettings(level);
  }
}
