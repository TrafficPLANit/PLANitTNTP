package org.goplanit.tntp.converter;

import java.util.List;

import org.goplanit.tntp.converter.demands.TntpDemandsReaderSettings;
import org.goplanit.tntp.converter.network.TntpNetworkReaderSettings;
import org.goplanit.tntp.converter.zoning.TntpZoningReaderSettings;
import org.goplanit.utils.settings.DurationWithUnitSettingsConverter;
import org.goplanit.utils.settings.SettingsSchema;
import org.goplanit.utils.settings.SpeedUnitSettingsConverter;

/**
 * The layout of the TNTP reader settings sources: the input source at the top level, then the section of the reader's
 * own type
 * <p>
 * For example, a network reader's source and a demands reader's source:
 * </p>
 * <pre>
 * planitTntpReaderSettings: 1
 * inputSource: ChicagoSketch_net.tntp
 * network:
 *   speedUnits: {distance: MILE, time: HOUR}
 *
 * planitTntpReaderSettings: 1
 * inputSource: ChicagoSketch_trips.tntp
 * demands:
 *   timePeriod:
 *     duration: {value: 1, unit: HOUR}
 * </pre>
 * <p>
 * The input source, on {@link TntpReaderSettings}, sits at the top level, so one source naming the network file serves
 * the network and the zoning reader; a reader's own keys sit in its section, durations written as a value and its
 * unit. The schema lists the sections, one class each, which extend the class giving the header, so it lives apart
 * from that class.
 * </p>
 *
 * @author markr
 */
public final class TntpReaderSettingsSchema {

  /** Not instantiable, everything is static */
  private TntpReaderSettingsSchema() {
  }

  /** the schema of every TNTP reader settings source */
  public static final SettingsSchema SCHEMA = new SettingsSchema(
      List.of(new DurationWithUnitSettingsConverter(), new SpeedUnitSettingsConverter()),
      TntpNetworkReaderSettings.class, TntpZoningReaderSettings.class, TntpDemandsReaderSettings.class);
}
