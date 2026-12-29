package org.goplanit.tntp.test;

import org.goplanit.converter.demands.DemandsConverter;
import org.goplanit.converter.demands.DemandsConverterFactory;
import org.goplanit.converter.network.NetworkConverter;
import org.goplanit.converter.network.NetworkConverterFactory;
import org.goplanit.converter.zoning.ZoningConverter;
import org.goplanit.converter.zoning.ZoningConverterFactory;
import org.goplanit.io.converter.demands.PlanitDemandsWriter;
import org.goplanit.io.converter.demands.PlanitDemandsWriterFactory;
import org.goplanit.io.converter.network.PlanitNetworkWriter;
import org.goplanit.io.converter.network.PlanitNetworkWriterFactory;
import org.goplanit.io.converter.zoning.PlanitZoningWriter;
import org.goplanit.io.converter.zoning.PlanitZoningWriterFactory;
import org.goplanit.io.test.PlanitAssertionUtils;
import org.goplanit.logging.Logging;
import org.goplanit.network.MacroscopicNetwork;
import org.goplanit.tntp.converter.demands.TntpDemandsReader;
import org.goplanit.tntp.converter.demands.TntpDemandsReaderFactory;
import org.goplanit.tntp.converter.demands.TntpDemandsReaderSettings;
import org.goplanit.tntp.converter.network.TntpNetworkReader;
import org.goplanit.tntp.converter.network.TntpNetworkReaderFactory;
import org.goplanit.tntp.converter.network.TntpNetworkReaderSettings;
import org.goplanit.tntp.converter.zoning.TntpZoningReader;
import org.goplanit.tntp.converter.zoning.TntpZoningReaderFactory;
import org.goplanit.tntp.converter.zoning.TntpZoningReaderSettings;
import org.goplanit.tntp.enums.NetworkFileColumnType;
import org.goplanit.utils.geo.PlanitCrsUtils;
import org.goplanit.utils.geo.PlanitJtsCrsUtils;
import org.goplanit.utils.id.IdGenerator;
import org.goplanit.utils.id.IdGroupingToken;
import org.goplanit.utils.locale.CountryNames;
import org.goplanit.utils.network.layer.macroscopic.MacroscopicLinkSegment;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.unit.SpeedUnit;
import org.goplanit.utils.unit.Unit;
import org.goplanit.utils.unit.UnitGroup;
import org.junit.jupiter.api.*;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * JUnit test cases for converting various test networks from TNTP format to another format
 * 
 * @author markr
 *
 */
public class TntpConversionTests {

  /** the logger */
  private static Logger LOGGER = null;

  private static final Path RESOURCE_PATH = Path.of("src","test","resources");
     
  private static final Path CHICAGO_NETWORK_FILE =
      Path.of(RESOURCE_PATH.toString(),"ChicagoSketch","ChicagoSketch_net.tntp");
  private static final Path CHICAGO_NODE_FILE =
      Path.of(RESOURCE_PATH.toString(),"ChicagoSketch","ChicagoSketch_node.tntp");
  private static final Path CHICAGO_DEMAND_FILE =
      Path.of(RESOURCE_PATH.toString(),"ChicagoSketch","ChicagoSketch_trips.tntp");
  
  private static final Path SIOUXFALLS_NETWORK_FILE =
      Path.of(RESOURCE_PATH.toString(),"SiouxFalls","SiouxFalls_net.tntp");
  private static final Path SIOUXFALLS_NODE_FILE =
      Path.of(RESOURCE_PATH.toString(),"SiouxFalls","SiouxFalls_node.tntp");
  private static final Path SIOUXFALLS_DEMAND_FILE =
      Path.of(RESOURCE_PATH.toString(),"SiouxFalls","SiouxFalls_trips.tntp");

  private static final Path GOLDCOAST_NETWORK_FILE =
      Path.of(RESOURCE_PATH.toString(),"GoldCoast","Goldcoast_network_2016_01.tntp");
  private static final Path GOLDCOAST_NODE_FILE =
      Path.of(RESOURCE_PATH.toString(),"GoldCoast","Goldcoast_nodes_2016_01.tntp");
  private static final Path GOLDCOAST_DEMAND_FILE =
      Path.of(RESOURCE_PATH.toString(),"GoldCoast","Goldcoast_trips_2016_01.tntp");

  /** the folder of the settings files of the Chicago readers */
  private static final Path CHICAGO_SETTINGS_DIR = Path.of(RESOURCE_PATH.toString(), "settings", "chicago");

  /**
   * The one source of a settings file of the Chicago readers
   *
   * @param fileName of the settings file in the folder of the Chicago settings files
   * @return the sources
   */
  private static List<SettingsSource> chicagoSettingsSources(String fileName) {
    return List.of(SettingsSource.ofFile(CHICAGO_SETTINGS_DIR.resolve(fileName)));
  }

  private static TntpNetworkReader createChicagoTntpNetworkReader(
      Path networkFileLocation, Path nodeFileLocation, double defaultMaxSpeedMpH, IdGroupingToken idToken) {
    return createChicagoTntpNetworkReader(
        networkFileLocation.toAbsolutePath().toString(),
        nodeFileLocation.toAbsolutePath().toString(),
        defaultMaxSpeedMpH,
        idToken);
  }
  
  /** Create TNTP reader suitable for Chicago network
   * 
   * @param networkFileLocation to use
   * @param nodeFileLocation to use
   * @param defaultMaxSpeedMpH to use
   * @param idToken 
   * @return pre-configured network reader
   */
  private static TntpNetworkReader createChicagoTntpNetworkReader(
      String networkFileLocation, String nodeFileLocation, double defaultMaxSpeedMpH, IdGroupingToken idToken) {
    var tntpReader = TntpNetworkReaderFactory.create(networkFileLocation, nodeFileLocation, idToken);
    
    // The following arrangement of columns is correct for Chicago Sketch (and Philadelphia), for other cities
    // the arrangement can be different.
    final Map<NetworkFileColumnType, Integer> networkFileColumns = new HashMap<>();
    networkFileColumns.put(NetworkFileColumnType.UPSTREAM_NODE_ID, 0);
    networkFileColumns.put(NetworkFileColumnType.DOWNSTREAM_NODE_ID, 1);
    networkFileColumns.put(NetworkFileColumnType.CAPACITY_PER_LANE, 2);
    networkFileColumns.put(NetworkFileColumnType.LENGTH, 3);
    networkFileColumns.put(NetworkFileColumnType.FREE_FLOW_TRAVEL_TIME, 4);
    networkFileColumns.put(NetworkFileColumnType.B, 5);
    networkFileColumns.put(NetworkFileColumnType.POWER, 6);
    networkFileColumns.put(NetworkFileColumnType.MAXIMUM_SPEED, 7);
    networkFileColumns.put(NetworkFileColumnType.TOLL, 8);
    networkFileColumns.put(NetworkFileColumnType.LINK_TYPE, 9);  
    
    /* reader configuration */
    tntpReader.getSettings().setNetworkFileColumns(networkFileColumns);
    tntpReader.getSettings().setSpeedUnits(SpeedUnit.of(Unit.MILE, Unit.HOUR));
    tntpReader.getSettings().setLengthUnits(Unit.MILE);
    tntpReader.getSettings().setCapacityPeriod(1, Unit.HOUR);
    tntpReader.getSettings().setFreeFlowTravelTimeUnits(Unit.MINUTE);
    tntpReader.getSettings().setDefaultMaximumSpeed(defaultMaxSpeedMpH);    
    tntpReader.getSettings().setCoordinateReferenceSystem("EPSG:26971");
    
    return tntpReader;
  }

  /** Create TNTP reader suitable for Sioux Falls network
   * 
   * @param networkFileLocation to use
   * @param nodeFileLocation to use
   * @param defaultMaxSpeedMpH to use
   * @param idToken 
   * @return pre-configured network reader
   */  
  private static TntpNetworkReader createSiouxFallsTntpNetworkReader(
      Path networkFileLocation, Path nodeFileLocation, double defaultMaxSpeedMpH, IdGroupingToken idToken) {
    var tntpReader = TntpNetworkReaderFactory.create(
        networkFileLocation.toAbsolutePath().toString(), nodeFileLocation.toAbsolutePath().toString(), idToken);
    
    // The following arrangement of columns is correct for SiouxFalls
    final Map<NetworkFileColumnType, Integer> networkFileColumns = new HashMap<>();
    networkFileColumns.put(NetworkFileColumnType.UPSTREAM_NODE_ID, 0);
    networkFileColumns.put(NetworkFileColumnType.DOWNSTREAM_NODE_ID, 1);
    networkFileColumns.put(NetworkFileColumnType.CAPACITY_PER_LANE, 2);
    networkFileColumns.put(NetworkFileColumnType.LENGTH, 3);
    networkFileColumns.put(NetworkFileColumnType.FREE_FLOW_TRAVEL_TIME, 4);
    networkFileColumns.put(NetworkFileColumnType.B, 5);
    networkFileColumns.put(NetworkFileColumnType.POWER, 6);
    networkFileColumns.put(NetworkFileColumnType.MAXIMUM_SPEED, 7);
    networkFileColumns.put(NetworkFileColumnType.TOLL, 8);
    networkFileColumns.put(NetworkFileColumnType.LINK_TYPE, 9);
    tntpReader.getSettings().setNetworkFileColumns(networkFileColumns);
    
    /* reader configuration */
    tntpReader.getSettings().setNetworkFileColumns(networkFileColumns);
    tntpReader.getSettings().setSpeedUnits(SpeedUnit.of(Unit.MILE, Unit.HOUR));
    tntpReader.getSettings().setLengthUnits(Unit.MILE);
    tntpReader.getSettings().setCapacityPeriod(1, Unit.HOUR);
    tntpReader.getSettings().setFreeFlowTravelTimeUnits(Unit.MINUTE);
    tntpReader.getSettings().setDefaultMaximumSpeed(defaultMaxSpeedMpH);    
                  
    return tntpReader;
  }

  /** Create TNTP reader suitable for GoldCoast network
   *
   * @param networkFileLocation to use
   * @param nodeFileLocation to use
   * @param defaultMaxSpeedMpH to use
   * @param idToken
   * @return pre-configured network reader
   */
  private static TntpNetworkReader createGoldCoastTntpNetworkReader(
      Path networkFileLocation, Path nodeFileLocation, double defaultMaxSpeedMpH, IdGroupingToken idToken) {
    var tntpReader = TntpNetworkReaderFactory.create(
        networkFileLocation.toAbsolutePath().toString(), nodeFileLocation.toAbsolutePath().toString(), idToken);

    // The following arrangement of columns is correct for GoldCoast
    final Map<NetworkFileColumnType, Integer> networkFileColumns = new HashMap<>();
    networkFileColumns.put(NetworkFileColumnType.UPSTREAM_NODE_ID, 0);
    networkFileColumns.put(NetworkFileColumnType.DOWNSTREAM_NODE_ID, 1);
    networkFileColumns.put(NetworkFileColumnType.CAPACITY_PER_LANE, 2);
    networkFileColumns.put(NetworkFileColumnType.LENGTH, 3);
    networkFileColumns.put(NetworkFileColumnType.FREE_FLOW_TRAVEL_TIME, 4);
    networkFileColumns.put(NetworkFileColumnType.B, 5);
    networkFileColumns.put(NetworkFileColumnType.POWER, 6);
    networkFileColumns.put(NetworkFileColumnType.MAXIMUM_SPEED, 7);
    networkFileColumns.put(NetworkFileColumnType.CRITICAL_SPEED, 8);
    networkFileColumns.put(NetworkFileColumnType.NUMBER_OF_LANES, 9);
    tntpReader.getSettings().setNetworkFileColumns(networkFileColumns);

    /* reader configuration */
    tntpReader.getSettings().setNetworkFileColumns(networkFileColumns);
    tntpReader.getSettings().setSpeedUnits(SpeedUnit.of(Unit.KM, Unit.HOUR));
    tntpReader.getSettings().setLengthUnits(Unit.KM);
    tntpReader.getSettings().setCapacityPeriod(1, Unit.HOUR);
    tntpReader.getSettings().setFreeFlowTravelTimeUnits(Unit.MINUTE);
    tntpReader.getSettings().setDefaultMaximumSpeed(defaultMaxSpeedMpH);

    /* set CRS */
    tntpReader.getSettings().setCoordinateReferenceSystem(PlanitCrsUtils.EPSG_CODE_FOR_WGS84);

    return tntpReader;
  }

  /**
   * The capacity of every link segment of a network's one layer added up
   *
   * @param network to add the capacities of
   * @return the total capacity, in pcu per hour
   */
  private static double totalCapacityPcuH(MacroscopicNetwork network) {
    return network.getTransportLayers().getFirst().getLinkSegments().stream()
        .mapToDouble(MacroscopicLinkSegment::getCapacityOrDefaultPcuH).sum();
  }
    
  public static final double DEFAULT_MAXIMUM_SPEED_MPH = 25.0;

  public static final double DEFAULT_MAXIMUM_SPEED_KPH = 50.0;

  @BeforeAll
  public static void setUp() throws Exception {
    if (LOGGER == null) {
      LOGGER = Logging.createLogger(TntpConversionTests.class);
    } 
  }

  @AfterAll
  public static void tearDown() {
    Logging.closeLogger(LOGGER);
  }

  /**
   * run garbage collection after each test as it apparently is not triggered properly within
   * Eclipse (or takes too long before being triggered)
   */
  @AfterEach
  public void afterTest() {
    IdGenerator.reset();
    System.gc();
  }

  /**
   * Test case which parses the TNTP Chicago network, zoning and trips files, loads it into PLANit memory model
   * and persists it as a PLANit network
   */
  @Test
  public void testTntp2PlanitNetworkChicago() {
    
    final Path PLANIT_OUTPUT_DIR = Path.of(RESOURCE_PATH.toString(),"testcases","planit","chicago");
    final Path PLANIT_REF_DIR = Path.of(RESOURCE_PATH.toString(),"planit","chicago");
    try {
            
      /* TNTP reader */
      var idToken = IdGenerator.createIdGroupingToken("testTntp2PlanitNetworkChicago");
      TntpNetworkReader tntpReader = createChicagoTntpNetworkReader(
              CHICAGO_NETWORK_FILE, CHICAGO_NODE_FILE, DEFAULT_MAXIMUM_SPEED_MPH, idToken );
      
      /* PLANit writer */
      PlanitNetworkWriter planitWriter = PlanitNetworkWriterFactory.create(
          PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), CountryNames.UNITED_STATES_OF_AMERICA);
      
      /* convert */
      NetworkConverter theConverter = NetworkConverterFactory.create(tntpReader, planitWriter);
      theConverter.convert();

      PlanitAssertionUtils.assertNetworkFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);

    } catch (final Exception e) {
      e.printStackTrace();
      LOGGER.severe( e.getMessage());
      fail(e.getMessage());
    }    
  }
   
  /**
   * Test case which parses the TNTP Chicago network, zoning and trips files, loads it into PLANit memory model
   * and persists it as a PLANit network
   */
  @Test
  public void testTntp2PlanitZoningChicago() {

    final Path PLANIT_OUTPUT_DIR = Path.of(RESOURCE_PATH.toString(),"testcases","planit","chicago");
    final Path PLANIT_REF_DIR = Path.of(RESOURCE_PATH.toString(),"planit","chicago");

    try {
      
      
      var idToken = IdGenerator.createIdGroupingToken("testTntp2PlanitZoningChicago");
      TntpNetworkReader tntpNetworkReader = createChicagoTntpNetworkReader(
              CHICAGO_NETWORK_FILE, CHICAGO_NODE_FILE, DEFAULT_MAXIMUM_SPEED_MPH, idToken);
      var planitNetwork = (MacroscopicNetwork) tntpNetworkReader.read();
      
      /* TNTP ZONING reader */
      TntpZoningReader tntpZoningReader = TntpZoningReaderFactory.create(
          CHICAGO_NETWORK_FILE.toAbsolutePath().toString(), planitNetwork, idToken);
      
      /* PLANit ZONING writer */
      PlanitZoningWriter planitWriter = PlanitZoningWriterFactory.create(
          PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), CountryNames.UNITED_STATES_OF_AMERICA, planitNetwork);
      
      /* convert */
      ZoningConverter theConverter = ZoningConverterFactory.create(tntpZoningReader, planitWriter);
      theConverter.convert();

      PlanitAssertionUtils.assertZoningFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);

    } catch (final Exception e) {
      e.printStackTrace();
      LOGGER.severe( e.getMessage());
      fail(e.getMessage());
    }    
  }  
  
  /**
   * Test case which parses the TNTP Chicago network, zoning and trips files, loads it into PLANit memory model
   * and persists it as a PLANit network
   */
  @Test
  public void testTntp2PlanitDemandsChicago() {

    final Path PLANIT_OUTPUT_DIR = Path.of(RESOURCE_PATH.toString(),"testcases","planit","chicago");
    final Path PLANIT_REF_DIR = Path.of(RESOURCE_PATH.toString(),"planit","chicago");

    try {
      
      /* TNTP network.zoning reader */
      var idToken = IdGenerator.createIdGroupingToken("testTntp2PlanitDemandsChicago");
      TntpNetworkReader tntpNetworkReader = createChicagoTntpNetworkReader(
          CHICAGO_NETWORK_FILE, CHICAGO_NODE_FILE, DEFAULT_MAXIMUM_SPEED_MPH, idToken);
      
      TntpZoningReader tntpZoningReader = TntpZoningReaderFactory.create(tntpNetworkReader);
      tntpZoningReader.getSettings().setNetworkFileLocation(CHICAGO_NETWORK_FILE.toAbsolutePath().toString());

      /* TNTP DEMAND reader */
      TntpDemandsReader tntpDemandsReader = TntpDemandsReaderFactory.create(tntpZoningReader);
      tntpDemandsReader.getSettings().setDemandFileLocation(CHICAGO_DEMAND_FILE.toAbsolutePath().toString());
      tntpDemandsReader.getSettings().setStartTimeSinceMidnight(8, Unit.HOUR);
      tntpDemandsReader.getSettings().setTimePeriodDuration(1, Unit.HOUR);     
      
      /* PLANit DEMAND writer */
      PlanitDemandsWriter planitWriter = PlanitDemandsWriterFactory.create();
      planitWriter.getSettings().setOutputDirectory(PLANIT_OUTPUT_DIR.toAbsolutePath().toString());
      
      /* convert */
      DemandsConverter theConverter = DemandsConverterFactory.create(tntpDemandsReader, planitWriter);
      theConverter.convert();

      PlanitAssertionUtils.assertDemandsFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);

      PlanitNetworkWriter networkWriter =
          PlanitNetworkWriterFactory.create(PLANIT_OUTPUT_DIR.toAbsolutePath().toString());
      networkWriter.write(tntpDemandsReader.getReferenceNetwork());
      PlanitAssertionUtils.assertNetworkFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);
      PlanitZoningWriter zoningWriter =
          PlanitZoningWriterFactory.create(
              PLANIT_OUTPUT_DIR.toAbsolutePath().toString(),
              CountryNames.UNITED_STATES_OF_AMERICA, tntpDemandsReader.getReferenceNetwork());
      zoningWriter.write(tntpDemandsReader.getReferenceZoning());
      PlanitAssertionUtils.assertZoningFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);

    } catch (final Exception e) {
      e.printStackTrace();
      LOGGER.severe( e.getMessage());
      fail(e.getMessage());
    }    
  }  
  
  /**
   * The Chicago network, zoning and demands read by readers whose settings are made from the files of
   * {@code settings/chicago}, the network file columns left to their default, are those the readers with settings
   * made in code read
   *
   * @throws Exception when the conversion fails
   */
  @Test
  public void testTntp2PlanitChicagoFromSettingsFiles() throws Exception {
    final Path PLANIT_OUTPUT_DIR =
        Path.of(RESOURCE_PATH.toString(), "testcases", "planit", "chicago_from_settings_files");
    final Path PLANIT_REF_DIR = Path.of(RESOURCE_PATH.toString(), "planit", "chicago");

    var idToken = IdGenerator.createIdGroupingToken("testTntp2PlanitChicagoFromSettingsFiles");
    var tntpNetworkReader = TntpNetworkReaderFactory.create(
        TntpNetworkReaderSettings.createFromYaml(chicagoSettingsSources("tntp_network_reader.yaml")),
        new MacroscopicNetwork(idToken));
    var tntpZoningReader = TntpZoningReaderFactory.create(
        TntpZoningReaderSettings.createFromYaml(chicagoSettingsSources("tntp_zoning_reader.yaml")), tntpNetworkReader);
    var tntpDemandsReader = TntpDemandsReaderFactory.create(
        TntpDemandsReaderSettings.createFromYaml(chicagoSettingsSources("tntp_demands_reader.yaml")), tntpZoningReader);

    var planitWriter = PlanitDemandsWriterFactory.create();
    planitWriter.getSettings().setOutputDirectory(PLANIT_OUTPUT_DIR.toAbsolutePath().toString());
    DemandsConverterFactory.create(tntpDemandsReader, planitWriter).convert();
    PlanitAssertionUtils.assertDemandsFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);

    PlanitNetworkWriterFactory.create(PLANIT_OUTPUT_DIR.toAbsolutePath().toString())
        .write(tntpDemandsReader.getReferenceNetwork());
    PlanitAssertionUtils.assertNetworkFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);
    PlanitZoningWriterFactory.create(PLANIT_OUTPUT_DIR.toAbsolutePath().toString(),
        CountryNames.UNITED_STATES_OF_AMERICA, tntpDemandsReader.getReferenceNetwork())
        .write(tntpDemandsReader.getReferenceZoning());
    PlanitAssertionUtils.assertZoningFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);
  }

  /**
   * Test case which parses the TNTP SiouxFalls network, zoning and trips files, loads it into PLANit memory model
   * and persists it as a PLANit network, demand, and zoning
   */
  @Test
  public void testTntp2PlanitSiouxFalls() {

    final Path PLANIT_OUTPUT_DIR = Path.of(RESOURCE_PATH.toString(),"testcases","planit","siouxfalls");
    final Path PLANIT_REF_DIR = Path.of(RESOURCE_PATH.toString(),"planit","siouxfalls");
    try {      
      /* TNTP network reader */
      var idToken = IdGenerator.createIdGroupingToken("testTntp2PlanitDemandsSiouxFalls");
      var tntpNetworkReader =
          createSiouxFallsTntpNetworkReader(
                  SIOUXFALLS_NETWORK_FILE, SIOUXFALLS_NODE_FILE, DEFAULT_MAXIMUM_SPEED_MPH, idToken);
      tntpNetworkReader.getSettings().setCapacityPeriod(8 /* about 8 hours */, Unit.HOUR);
      var planitNetwork = (MacroscopicNetwork) tntpNetworkReader.read();
      /* PLANit network writer */
      var planitNetworkWriter = PlanitNetworkWriterFactory.create(
              PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), CountryNames.UNITED_STATES_OF_AMERICA);
      planitNetworkWriter.write(planitNetwork);      
      
      /* TNTP zoning reader */
      var tntpZoningReader = TntpZoningReaderFactory.create(
              SIOUXFALLS_NETWORK_FILE.toAbsolutePath().toString(), planitNetwork, idToken);
      var zoning = tntpZoningReader.read();
      /* PLANit ZONING writer */
      var planitZoningWriter = PlanitZoningWriterFactory.create(
          PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), CountryNames.UNITED_STATES_OF_AMERICA, planitNetwork);
      planitZoningWriter.write(zoning);      
      
      /* TNTP DEMAND reader */
      var tntpDemandsReader = TntpDemandsReaderFactory.create(
              SIOUXFALLS_DEMAND_FILE.toAbsolutePath().toString(), planitNetwork, zoning, idToken);
      tntpDemandsReader.getSettings().setStartTimeSinceMidnight(8, Unit.HOUR);
      tntpDemandsReader.getSettings().setTimePeriodDuration(
              12*0.1 /* 10% of daily flow/capacity as per github readme*/, Unit.HOUR);
      /* PLANit DEMAND writer */
      var planitWriter = PlanitDemandsWriterFactory.create(PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), zoning);
      
      /* convert */
      var theConverter = DemandsConverterFactory.create(tntpDemandsReader, planitWriter);
      theConverter.convert();

      PlanitAssertionUtils.assertNetworkFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);
      PlanitAssertionUtils.assertZoningFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);
      PlanitAssertionUtils.assertDemandsFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);

    } catch (final Exception e) {
      e.printStackTrace();
      LOGGER.severe( e.getMessage());
      fail(e.getMessage());
    }    
  }

  /**
   * Test case which parses the TNTP GoldCoast network, zoning and trips files, loads it into PLANit memory model and
   * persists it as a PLANit network, demand, and zoning
   */
  @Test
  public void testTntp2PlanitGoldCoast() {

    final Path PLANIT_OUTPUT_DIR = Path.of(RESOURCE_PATH.toString(),"testcases","planit","GoldCoast");
    final Path PLANIT_REF_DIR = Path.of(RESOURCE_PATH.toString(),"planit","goldcoast");
    try {

      /* TNTP-->PLANit Network */
      var idToken = IdGenerator.createIdGroupingToken("testTntp2PlanitGoldCoast");
      TntpNetworkReader tntpReader = createGoldCoastTntpNetworkReader(
          GOLDCOAST_NETWORK_FILE, GOLDCOAST_NODE_FILE, DEFAULT_MAXIMUM_SPEED_KPH, idToken );

      PlanitNetworkWriter planitWriter = PlanitNetworkWriterFactory.create(
          PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), CountryNames.AUSTRALIA);
      var network = tntpReader.read();
      planitWriter.write(network);

      /* TNTP-->PLANit Zoning */
      var tntpZoningReader = TntpZoningReaderFactory.create(
          GOLDCOAST_NETWORK_FILE.toAbsolutePath().toString(), network, idToken);
      var zoning = tntpZoningReader.read();
      var planitZoningWriter = PlanitZoningWriterFactory.create(
          PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), CountryNames.AUSTRALIA, network);
      planitZoningWriter.write(zoning);

      /* TNTP -->PLANit Demands */
      var tntpDemandsReader = TntpDemandsReaderFactory.create(
              GOLDCOAST_DEMAND_FILE.toAbsolutePath().toString(), network, zoning, idToken);
      tntpDemandsReader.getSettings().setStartTimeSinceMidnight(8, Unit.HOUR);
      tntpDemandsReader.getSettings().setTimePeriodDuration(1, Unit.HOUR);
      var demands = tntpDemandsReader.read();
      /* PLANit DEMAND writer */
      var planitDemandsWriter = PlanitDemandsWriterFactory.create(
              PLANIT_OUTPUT_DIR.toAbsolutePath().toString(), zoning);
      planitDemandsWriter.write(demands);

      PlanitAssertionUtils.assertNetworkFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);
      PlanitAssertionUtils.assertZoningFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);
      PlanitAssertionUtils.assertDemandsFilesSimilar(PLANIT_OUTPUT_DIR, PLANIT_REF_DIR);

    } catch (final Exception e) {
      e.printStackTrace();
      LOGGER.severe( e.getMessage());
      fail(e.getMessage());
    }
  }

  /**
   * The capacities of the Chicago network file read as given per minute are 60 times those read as given per hour: the
   * reader scales each capacity to one hour by the length of the period it is given per
   */
  @Test
  public void testCapacitiesScaledToOneHourByTheirPeriodChicago() {
    var perHour = createChicagoTntpNetworkReader(CHICAGO_NETWORK_FILE, CHICAGO_NODE_FILE, DEFAULT_MAXIMUM_SPEED_MPH,
        IdGenerator.createIdGroupingToken("capacityPerHour"));
    var perMinute = createChicagoTntpNetworkReader(CHICAGO_NETWORK_FILE, CHICAGO_NODE_FILE, DEFAULT_MAXIMUM_SPEED_MPH,
        IdGenerator.createIdGroupingToken("capacityPerMinute"));
    perMinute.getSettings().setCapacityPeriod(1, Unit.MINUTE);

    var totalPerHour = totalCapacityPcuH((MacroscopicNetwork) perHour.read());
    assertEquals(60 * totalPerHour, totalCapacityPcuH((MacroscopicNetwork) perMinute.read()), 1e-6 * totalPerHour);
  }


  /**
   * Two links in the same direction between the same nodes, with the same length, are two links in that direction:
   * the second is not taken as the opposite direction of the first
   */
  @Test
  public void testTntpParallelLinksInSameDirection() {
    final Path networkFile = Path.of(RESOURCE_PATH.toString(), "ParallelLinks", "ParallelLinks_net.tntp");
    final Path nodeFile = Path.of(RESOURCE_PATH.toString(), "ParallelLinks", "ParallelLinks_node.tntp");
    var network = (MacroscopicNetwork) createSiouxFallsTntpNetworkReader(
        networkFile, nodeFile, DEFAULT_MAXIMUM_SPEED_MPH, IdGenerator.createIdGroupingToken("testTntpParallelLinksInSameDirection")).read();
    var layer = network.getTransportLayers().getFirst();

    Assertions.assertEquals(4, layer.getLinkSegments().size());
    Assertions.assertEquals(3, layer.getLinks().size());
    Assertions.assertEquals(2, layer.getLinkSegments().stream().filter(
        ls -> ls.getUpstreamNode().getExternalId().equals("1") && ls.getDownstreamNode().getExternalId().equals("2"))
        .count());
    Assertions.assertEquals(1, layer.getLinkSegments().stream().filter(
        ls -> ls.getUpstreamNode().getExternalId().equals("2") && ls.getDownstreamNode().getExternalId().equals("1"))
        .count());
  }

}
