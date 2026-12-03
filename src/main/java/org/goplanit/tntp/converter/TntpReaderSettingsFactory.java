package org.goplanit.tntp.converter;

import java.util.List;

import org.goplanit.tntp.converter.demands.TntpDemandsReaderSettings;
import org.goplanit.tntp.converter.network.TntpNetworkReaderSettings;
import org.goplanit.tntp.converter.zoning.TntpZoningReaderSettings;
import org.goplanit.utils.exceptions.ProblemsRunTimeException;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.settings.SettingsYamlLoader;

/**
 * Makes the settings of each TNTP reader from YAML settings files and text
 * <p>
 * For example, network reader settings made from a file, then a reader given them:
 * </p>
 * <pre>
 * var settings = TntpReaderSettingsFactory.createNetworkReaderSettingsFromYaml(
 *     List.of(SettingsSource.ofFile(Path.of("chicago_network.yaml"))));
 * var reader = TntpNetworkReaderFactory.create(settings);
 * </pre>
 * <p>
 * It is the one place to find how TNTP reader settings are made from files. The sources follow
 * {@link TntpReaderSettingsSchema#SCHEMA} and apply in order, a later source winning for a replacing key: the input
 * source at the top level, each reader's own keys in the section of its type. Every problem in the sources is reported
 * together, see {@link ProblemsRunTimeException}. The settings made are ordinary settings, so
 * nothing that takes settings changes, and code changing them afterwards wins.
 * </p>
 *
 * @author markr
 */
public final class TntpReaderSettingsFactory {

  /** Not instantiable, everything is static */
  private TntpReaderSettingsFactory() {
  }

  /**
   * Network reader settings made from YAML sources
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static TntpNetworkReaderSettings createNetworkReaderSettingsFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(TntpReaderSettingsSchema.SCHEMA, sources).create(TntpNetworkReaderSettings.class);
  }

  /**
   * Zoning reader settings made from YAML sources
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static TntpZoningReaderSettings createZoningReaderSettingsFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(TntpReaderSettingsSchema.SCHEMA, sources).create(TntpZoningReaderSettings.class);
  }

  /**
   * Demands reader settings made from YAML sources
   *
   * @param sources in the order they apply
   * @return the settings
   * @throws ProblemsRunTimeException holding every problem found in the sources
   */
  public static TntpDemandsReaderSettings createDemandsReaderSettingsFromYaml(List<SettingsSource> sources) {
    return new SettingsYamlLoader(TntpReaderSettingsSchema.SCHEMA, sources).create(TntpDemandsReaderSettings.class);
  }
}
