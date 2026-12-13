package org.goplanit.tntp.converter.network;

import java.net.URL;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.goplanit.tntp.converter.TntpReaderSettings;
import org.goplanit.tntp.enums.NetworkFileColumnType;
import org.goplanit.utils.geo.PlanitCrsUtils;
import org.goplanit.utils.geo.PlanitJtsCrsUtils;
import org.goplanit.utils.misc.LoggingUtils;
import org.goplanit.utils.settings.annotations.SettingsKeyLevel;
import org.goplanit.utils.settings.annotations.SettingsRead;
import org.goplanit.utils.settings.annotations.SettingsWrite;
import org.goplanit.utils.unit.DistanceUnit;
import org.goplanit.utils.unit.DurationWithUnit;
import org.goplanit.utils.unit.SpeedUnit;
import org.goplanit.utils.unit.TimeUnit;
import org.goplanit.utils.unit.Unit;

/**
 * The TNTP network reader settings a settings file can set: the network and node coordinates files, the coordinate
 * reference system of the coordinates, the columns and units of the network file, and the period its capacities are
 * given per
 * <p>
 * For example, the Chicago Sketch network, its columns the standard ones:
 * </p>
 * <pre>
 * planitTntpReaderSettings: 1
 * inputSource: ChicagoSketch_net.tntp
 * network:
 *   nodeCoordinateFile: ChicagoSketch_node.tntp
 *   sourceCrs: EPSG:26971
 *   speedUnits: {distance: MILE, time: HOUR}
 *   lengthUnits: MILE
 *   freeFlowTravelTimeUnits: MINUTE
 * </pre>
 * <p>
 * It holds every key of the network reader, so the methods for code only, such as setting a file by its text or the
 * capacity period by its value and unit apart, sit on {@link TntpNetworkReaderSettings}, which extends this class.
 * </p>
 *
 * @author markr
 */
public abstract class TntpNetworkReaderYamlKeyedSettings extends TntpReaderSettings {

  /** logger to use */
  private static final Logger LOGGER = Logger.getLogger(TntpNetworkReaderYamlKeyedSettings.class.getCanonicalName());

  /** the node coordinates file, null when not given */
  private URL nodeCoordinateFile = null;

  /** the coordinate reference system of the node coordinates */
  private CoordinateReferenceSystem sourceCrs = DEFAULT_SOURCE_CRS;

  /** read each node's coordinates the other way round, the y before the x */
  private boolean swapNodeCoordinates = DEFAULT_SWAP_NODE_COORDINATES;

  /** the column of the network file each value is in, counting from 0 */
  private Map<NetworkFileColumnType, Integer> networkFileColumns = DEFAULT_NETWORK_FILE_COLUMNS;

  /** the unit of the speeds of the network file */
  private SpeedUnit speedUnits = DEFAULT_SPEED_UNITS;

  /** the unit of the lengths of the network file */
  private DistanceUnit lengthUnits = DEFAULT_LENGTH_UNITS;

  /** the unit of the free flow travel times of the network file */
  private TimeUnit freeFlowTravelTimeUnits = DEFAULT_FREE_FLOW_TRAVEL_TIME_UNITS;

  /** the period the capacities of the network file are given per */
  private DurationWithUnit capacityPeriod = DEFAULT_CAPACITY_PERIOD;

  /** the speed of a link whose free flow travel time the network file does not give, in its speed units */
  private double defaultMaximumSpeed = DEFAULT_MAXIMUM_SPEED;

  /** Constructor, without a network file */
  protected TntpNetworkReaderYamlKeyedSettings() {
    super();
  }

  /** the default coordinate reference system of the node coordinates: the Cartesian one, EPSG:404000 */
  public static final CoordinateReferenceSystem DEFAULT_SOURCE_CRS = PlanitJtsCrsUtils.CARTESIANCRS;

  /** the default: node coordinates read the x before the y */
  public static final boolean DEFAULT_SWAP_NODE_COORDINATES = false;

  /**
   * the default columns of the network file, the standard TNTP ones: upstream node 0, downstream node 1, capacity 2,
   * length 3, free flow travel time 4, B 5, power 6, maximum speed 7, toll 8, link type 9
   */
  public static final Map<NetworkFileColumnType, Integer> DEFAULT_NETWORK_FILE_COLUMNS;

  static {
    var columns = new LinkedHashMap<NetworkFileColumnType, Integer>();
    columns.put(NetworkFileColumnType.UPSTREAM_NODE_ID, 0);
    columns.put(NetworkFileColumnType.DOWNSTREAM_NODE_ID, 1);
    columns.put(NetworkFileColumnType.CAPACITY_PER_LANE, 2);
    columns.put(NetworkFileColumnType.LENGTH, 3);
    columns.put(NetworkFileColumnType.FREE_FLOW_TRAVEL_TIME, 4);
    columns.put(NetworkFileColumnType.B, 5);
    columns.put(NetworkFileColumnType.POWER, 6);
    columns.put(NetworkFileColumnType.MAXIMUM_SPEED, 7);
    columns.put(NetworkFileColumnType.TOLL, 8);
    columns.put(NetworkFileColumnType.LINK_TYPE, 9);
    DEFAULT_NETWORK_FILE_COLUMNS = Collections.unmodifiableMap(columns);
  }

  /** the default unit of the speeds of the network file */
  public static final SpeedUnit DEFAULT_SPEED_UNITS = SpeedUnit.of(Unit.KM, Unit.HOUR);

  /** the default unit of the lengths of the network file */
  public static final DistanceUnit DEFAULT_LENGTH_UNITS = Unit.KM;

  /** the default unit of the free flow travel times of the network file */
  public static final TimeUnit DEFAULT_FREE_FLOW_TRAVEL_TIME_UNITS = Unit.HOUR;

  /** the default period the capacities of the network file are given per: one hour */
  public static final DurationWithUnit DEFAULT_CAPACITY_PERIOD = DurationWithUnit.of(1, Unit.HOUR);

  /** the default speed of a link whose free flow travel time the network file does not give: none */
  public static final double DEFAULT_MAXIMUM_SPEED = 0;

  /**
   * The node coordinates file to read
   *
   * @return the file, null when not given
   */
  @SettingsRead(key = "nodeCoordinateFile")
  public URL getNodeCoordinateFile() {
    return nodeCoordinateFile;
  }

  /**
   * Set the node coordinates file to read
   *
   * @param nodeCoordinateFile to read, null for none
   */
  @SettingsWrite(key = "nodeCoordinateFile", level = SettingsKeyLevel.STANDARD,
      description = "The node coordinates file to read, as a path relative to this settings file or a URL")
  public void setNodeCoordinateFile(URL nodeCoordinateFile) {
    this.nodeCoordinateFile = nodeCoordinateFile;
  }

  /**
   * The coordinate reference system of the node coordinates
   *
   * @return the coordinate reference system
   */
  @SettingsRead(key = "sourceCrs")
  public CoordinateReferenceSystem getSourceCrs() {
    return sourceCrs;
  }

  /**
   * Set the coordinate reference system of the node coordinates
   *
   * @param sourceCrs to use
   */
  @SettingsWrite(key = "sourceCrs", level = SettingsKeyLevel.STANDARD,
      description = "The coordinate reference system of the node coordinates, by its code, such as EPSG:26971; the "
          + "Cartesian one, EPSG:404000, by default")
  public void setSourceCrs(CoordinateReferenceSystem sourceCrs) {
    this.sourceCrs = sourceCrs;
  }

  /**
   * Whether each node's coordinates are read the other way round, the y before the x
   *
   * @return true when they are
   */
  @SettingsRead(key = "swapNodeCoordinates")
  public boolean isSwapNodeCoordinates() {
    return swapNodeCoordinates;
  }

  /**
   * Set whether each node's coordinates are read the other way round, the y before the x
   *
   * @param swapNodeCoordinates true when they are
   */
  @SettingsWrite(key = "swapNodeCoordinates", level = SettingsKeyLevel.UNCOMMON,
      description = "Read each node's coordinates the other way round, the y before the x")
  public void setSwapNodeCoordinates(boolean swapNodeCoordinates) {
    this.swapNodeCoordinates = swapNodeCoordinates;
  }

  /**
   * The column of the network file each value is in, counting from 0
   *
   * @return the column of each value
   */
  @SettingsRead(key = "networkFileColumns")
  public Map<NetworkFileColumnType, Integer> getNetworkFileColumns() {
    return networkFileColumns;
  }

  /**
   * Set the column of the network file each value is in, counting from 0, replacing the columns as a whole
   *
   * @param networkFileColumns the column of each value
   */
  @SettingsWrite(key = "networkFileColumns", level = SettingsKeyLevel.UNCOMMON,
      description = "The column of the network file each value is in, counting from 0, by the value: UPSTREAM_NODE_ID, "
          + "DOWNSTREAM_NODE_ID, CAPACITY_PER_LANE, LENGTH, MAXIMUM_SPEED, LINK_TYPE, B, POWER, TOLL, "
          + "FREE_FLOW_TRAVEL_TIME, CRITICAL_SPEED or NUMBER_OF_LANES")
  public void setNetworkFileColumns(Map<NetworkFileColumnType, Integer> networkFileColumns) {
    this.networkFileColumns = networkFileColumns;
  }

  /**
   * The unit of the speeds of the network file
   *
   * @return the unit
   */
  @SettingsRead(key = "speedUnits")
  public SpeedUnit getSpeedUnits() {
    return speedUnits;
  }

  /**
   * Set the unit of the speeds of the network file
   *
   * @param speedUnits the unit
   */
  @SettingsWrite(key = "speedUnits", level = SettingsKeyLevel.STANDARD,
      description = "The unit of the speeds of the network file, by its distance unit, KM, METER, MILE, FOOT or "
          + "NAUTICAL_MILE, and the time unit it is per, HOUR, MINUTE, SECOND or MILLISECOND")
  public void setSpeedUnits(SpeedUnit speedUnits) {
    this.speedUnits = speedUnits;
  }

  /**
   * The unit of the lengths of the network file
   *
   * @return the unit
   */
  @SettingsRead(key = "lengthUnits")
  public DistanceUnit getLengthUnits() {
    return lengthUnits;
  }

  /**
   * Set the unit of the lengths of the network file
   *
   * @param lengthUnits the unit
   */
  @SettingsWrite(key = "lengthUnits", level = SettingsKeyLevel.STANDARD,
      description = "The unit of the lengths of the network file: KM, METER, MILE, FOOT or NAUTICAL_MILE")
  public void setLengthUnits(DistanceUnit lengthUnits) {
    this.lengthUnits = lengthUnits;
  }

  /**
   * The unit of the free flow travel times of the network file
   *
   * @return the unit
   */
  @SettingsRead(key = "freeFlowTravelTimeUnits")
  public TimeUnit getFreeFlowTravelTimeUnits() {
    return freeFlowTravelTimeUnits;
  }

  /**
   * Set the unit of the free flow travel times of the network file
   *
   * @param freeFlowTravelTimeUnits the unit
   */
  @SettingsWrite(key = "freeFlowTravelTimeUnits", level = SettingsKeyLevel.STANDARD,
      description = "The unit of the free flow travel times of the network file: HOUR, MINUTE, SECOND or MILLISECOND")
  public void setFreeFlowTravelTimeUnits(TimeUnit freeFlowTravelTimeUnits) {
    this.freeFlowTravelTimeUnits = freeFlowTravelTimeUnits;
  }

  /**
   * The period the capacities of the network file are given per, such as one hour for capacities in pcu per hour
   *
   * @return the period
   */
  @SettingsRead(key = "capacityPeriod")
  public DurationWithUnit getCapacityPeriod() {
    return capacityPeriod;
  }

  /**
   * Set the period the capacities of the network file are given per, such as one hour for capacities in pcu per hour
   *
   * @param capacityPeriod the period
   */
  @SettingsWrite(key = "capacityPeriod", level = SettingsKeyLevel.STANDARD,
      description = "The period the capacities of the network file are given per, by its value and unit: HOUR, "
          + "MINUTE, SECOND or MILLISECOND")
  public void setCapacityPeriod(DurationWithUnit capacityPeriod) {
    this.capacityPeriod = capacityPeriod;
  }

  /**
   * The speed of a link whose free flow travel time the network file does not give, in the speed units of the file
   *
   * @return the speed, 0 for none
   */
  @SettingsRead(key = "defaultMaximumSpeed")
  public double getDefaultMaximumSpeed() {
    return defaultMaximumSpeed;
  }

  /**
   * Set the speed of a link whose free flow travel time the network file does not give, in the speed units of the file
   *
   * @param defaultMaximumSpeed the speed, 0 for none
   */
  @SettingsWrite(key = "defaultMaximumSpeed", level = SettingsKeyLevel.STANDARD,
      description = "The speed of a link whose free flow travel time the network file does not give, in the speed "
          + "units of the network file; 0 for none")
  public void setDefaultMaximumSpeed(double defaultMaximumSpeed) {
    this.defaultMaximumSpeed = defaultMaximumSpeed;
  }

  /**
   * Put every key back to its default, the network file included
   */
  @Override
  public void reset() {
    super.reset();
    this.nodeCoordinateFile = null;
    this.sourceCrs = DEFAULT_SOURCE_CRS;
    this.swapNodeCoordinates = DEFAULT_SWAP_NODE_COORDINATES;
    this.networkFileColumns = DEFAULT_NETWORK_FILE_COLUMNS;
    this.speedUnits = DEFAULT_SPEED_UNITS;
    this.lengthUnits = DEFAULT_LENGTH_UNITS;
    this.freeFlowTravelTimeUnits = DEFAULT_FREE_FLOW_TRAVEL_TIME_UNITS;
    this.capacityPeriod = DEFAULT_CAPACITY_PERIOD;
    this.defaultMaximumSpeed = DEFAULT_MAXIMUM_SPEED;
  }

  /**
   * Log every key, the network file included
   *
   * @param level indentation level to apply
   */
  @Override
  public void logSettings(int level) {
    super.logSettings(level);
    LOGGER.info(LoggingUtils.settingsValue("Node coordinate file", getNodeCoordinateFile(), level));
    LOGGER.info(LoggingUtils.settingsValue("Source CRS", PlanitCrsUtils.extractSrsName(getSourceCrs()), level));
    LOGGER.info(LoggingUtils.settingsValue("Swap node coordinates", isSwapNodeCoordinates(), level));
    LOGGER.info(LoggingUtils.settingsValue("Network file columns", getNetworkFileColumns(), level));
    LOGGER.info(LoggingUtils.settingsValue("Speed units", getSpeedUnits(), level));
    LOGGER.info(LoggingUtils.settingsValue("Length units", getLengthUnits(), level));
    LOGGER.info(LoggingUtils.settingsValue("Free flow travel time units", getFreeFlowTravelTimeUnits(), level));
    LOGGER.info(LoggingUtils.settingsValue("Capacity period", getCapacityPeriod(), level));
    LOGGER.info(LoggingUtils.settingsValue("Default max speed", getDefaultMaximumSpeed(), level));
  }
}
