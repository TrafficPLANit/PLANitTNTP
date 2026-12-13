package org.goplanit.tntp.converter.network;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.goplanit.tntp.converter.TntpReaderSettingsSchema;
import org.goplanit.utils.exceptions.ProblemsRunTimeException;
import org.goplanit.utils.math.TypeConversionUtil;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.settings.SettingsYamlLoader;
import org.goplanit.utils.settings.annotations.CoveredBySettingsKey;
import org.goplanit.utils.unit.DurationWithUnit;
import org.goplanit.utils.unit.TimeUnit;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsSection;

/**
 * Settings for the TNTP network reader: every key of {@link TntpNetworkReaderYamlKeyedSettings}, and the methods for
 * code only, setting the network and node coordinates files and the coordinate reference system by their text, and the
 * capacity period by its value and unit apart
 * <p>
 * For example, the Chicago Sketch network set in code:
 * </p>
 * <pre>
 * var settings = new TntpNetworkReaderSettings();
 * settings.setNetworkFile("ChicagoSketch_net.tntp");
 * settings.setCapacityPeriod(1, Unit.HOUR);
 * </pre>
 * <p>
 * It exists so code can set what a settings file gives in the form code has at hand: a file as text, relative to the
 * working folder, and a period as a number and a unit.
 * </p>
 *
 * @author gman, markr
 */
@SettingsSection(key = "network", level = SettingsKeyLevel.STANDARD,
    description = "The settings of reading the network")
public class TntpNetworkReaderSettings extends TntpNetworkReaderYamlKeyedSettings {

  private static final Logger LOGGER = Logger.getLogger(TntpNetworkReaderSettings.class.getCanonicalName());

  /**
   * Network reader settings made from settings files, such as
   * <pre>
   * planitTntpReaderSettings: 1
   * inputSource: ChicagoSketch_net.tntp
   * network:
   *   speedUnits: {distance: MILE, time: HOUR}
   * </pre>
   * <p>
   * The sources apply in order, a later one winning for a replacing key.
   * </p>
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static TntpNetworkReaderSettings createFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(TntpReaderSettingsSchema.SCHEMA, sources).create(TntpNetworkReaderSettings.class);
  }

  /** Constructor, without a network file */
  public TntpNetworkReaderSettings() {
    super();
  }

  /**
   * Set the network file to read
   *
   * @param networkFile to read, a path relative to the working folder or a URL
   */
  @CoveredBySettingsKey("inputSource")
  public void setNetworkFile(String networkFile) {
    setInputSource(networkFile);
  }

  /**
   * Set the node coordinates file to read
   *
   * @param nodeCoordinateFile to read, a path relative to the working folder or a URL, null for none
   */
  @CoveredBySettingsKey("nodeCoordinateFile")
  public void setNodeCoordinateFile(String nodeCoordinateFile) {
    URL file =
        nodeCoordinateFile == null ? null : TypeConversionUtil.fromString(nodeCoordinateFile, URL.class, Path.of(""));
    setNodeCoordinateFile(file);
  }

  /**
   * Set the coordinate reference system of the node coordinates by its code
   *
   * @param coordinateReferenceSystem code, such as EPSG:26971, null for the default, the Cartesian one
   * @throws IllegalArgumentException when the code names no coordinate reference system
   */
  @CoveredBySettingsKey("sourceCrs")
  public void setCoordinateReferenceSystem(String coordinateReferenceSystem) {
    setSourceCrs(coordinateReferenceSystem == null ? DEFAULT_SOURCE_CRS :
        TypeConversionUtil.fromString(coordinateReferenceSystem, CoordinateReferenceSystem.class, null));
  }

  /**
   * Set the period the capacities of the network file are given per, such as 1 {@code Unit.HOUR} for capacities in pcu
   * per hour
   *
   * @param duration of the period, in the unit
   * @param unit of the duration
   */
  @CoveredBySettingsKey("capacityPeriod")
  public void setCapacityPeriod(final Number duration, final TimeUnit unit) {
    setCapacityPeriod(DurationWithUnit.of(duration.doubleValue(), unit));
  }

  /**
   * Log the header, then every key
   *
   * @param level indentation level to apply
   */
  @Override
  public void logSettings(int level) {
    LOGGER.info(LoggingUtils.settingsHeader("TNTP Network Reader Settings"));
    super.logSettings(level);
  }
}
