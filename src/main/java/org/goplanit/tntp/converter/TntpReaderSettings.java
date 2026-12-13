package org.goplanit.tntp.converter;

import java.net.URL;

import org.goplanit.converter.FileBasedConverterReaderSettings;
import org.goplanit.utils.settings.SettingsSchema;
import org.goplanit.utils.settings.YamlWriteSettingsSupport;
import org.goplanit.utils.settings.annotations.SettingsHeader;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsWrite;

/**
 * The settings every TNTP reader has: the TNTP file it reads, its input source
 * <p>
 * The settings files of the TNTP network, zoning and demands readers start with {@code planitTntpReaderSettings: 1},
 * one header for all of them, so a file can be stacked under any of them, such as one naming the network file for the
 * network and the zoning reader, which both read it. The input source sits at the top level, each reader's own keys in
 * the section of its type. For example, the network reader's:
 * </p>
 * <pre>
 * planitTntpReaderSettings: 1
 * inputSource: ChicagoSketch_net.tntp
 * network:
 *   nodeCoordinateFile: ChicagoSketch_node.tntp
 *   speedUnits: {distance: MILE, time: HOUR}
 * </pre>
 * <p>
 * It exists to give the readers' settings that header and the one layout their files follow
 * ({@link TntpReaderSettingsSchema}), durations included, written as a value and its unit.
 * </p>
 *
 * @author markr
 */
@SettingsHeader(key = "planitTntpReaderSettings", version = 1)
public abstract class TntpReaderSettings extends FileBasedConverterReaderSettings implements YamlWriteSettingsSupport {

  /** Constructor, without an input source */
  protected TntpReaderSettings() {
    super();
  }

  /**
   * Constructor
   *
   * @param inputSource the TNTP file to read
   */
  protected TntpReaderSettings(URL inputSource) {
    super(inputSource);
  }

  /**
   * Set the input source, the key described for TNTP and declared here so it sits at the top level of every reader's
   * settings file
   *
   * @param inputSource to read
   */
  @Override
  @SettingsWrite(key = "inputSource", level = SettingsKeyLevel.STANDARD, description = "The TNTP file to read, such " +
      "as ChicagoSketch_net.tntp, as a path relative to this settings file or a URL")
  public void setInputSource(final URL inputSource) {
    super.setInputSource(inputSource);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SettingsSchema getSettingsSchema() {
    return TntpReaderSettingsSchema.SCHEMA;
  }
}
