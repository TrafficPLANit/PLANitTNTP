package org.goplanit.tntp.test;

import org.goplanit.logging.Logging;
import org.goplanit.tntp.converter.TntpReaderSettingsFactory;
import org.goplanit.tntp.converter.demands.TntpDemandsReaderSettings;
import org.goplanit.tntp.converter.network.TntpNetworkReaderSettings;
import org.goplanit.tntp.converter.zoning.TntpZoningReaderSettings;
import org.goplanit.tntp.enums.NetworkFileColumnType;
import org.goplanit.utils.geo.PlanitJtsCrsUtils;
import org.goplanit.utils.settings.SettingsSource;
import org.goplanit.utils.settings.problem.SettingsProblemKind;
import org.goplanit.utils.test.SettingsYamlAssertionUtils;
import org.goplanit.utils.unit.DurationWithUnit;
import org.goplanit.utils.unit.Unit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests the settings files of the TNTP network, zoning and demands readers: every key read from a file and written out
 * again, the global defaults written out, a reset, files of another header refused, stacked files, keys refused, files
 * found next to the settings file, and the defaults a file need not give
 *
 * @author markr
 */
public class TntpSettingsFilesTest {

  /** the folder of the settings files of each reader, absolute so a relative input source in them resolves to one */
  private static final Path SETTINGS_DIR = Path.of("src", "test", "resources", "settings").toAbsolutePath();

  /** the header of TNTP reader settings */
  private static final String READER_HEADER = "planitTntpReaderSettings: 1\n";

  /** the logger, giving the log output PLANit's format */
  private static Logger LOGGER = null;

  /**
   * The file of every key not at its default of a reader
   *
   * @param prefix of the reader's files
   * @return the file
   */
  private static Path everyKeyNotDefaultFile(String prefix) {
    return SETTINGS_DIR.resolve(prefix + "_every_key_not_default.yaml");
  }

  /**
   * The file of the global defaults of a reader
   *
   * @param prefix of the reader's files
   * @return the file
   */
  private static Path globalDefaultsFile(String prefix) {
    return SETTINGS_DIR.resolve(prefix + "_global_defaults.yaml");
  }

  /**
   * Network reader settings made from the text of one source
   *
   * @param body of the source, after its header
   * @return the settings
   */
  private static TntpNetworkReaderSettings networkSettingsOf(String body) {
    return TntpReaderSettingsFactory.createNetworkReaderSettingsFromYaml(
        List.of(SettingsSource.ofText(READER_HEADER + body)));
  }

  /**
   * A file written in the test folder
   *
   * @param relativePath of the file in the test folder
   * @param text of the file, its header included
   * @return the file
   * @throws IOException when the file cannot be written
   */
  private Path writeFile(String relativePath, String text) throws IOException {
    var file = tempDir.resolve(relativePath);
    Files.createDirectories(file.getParent());
    return Files.writeString(file, text);
  }

  /**
   * Create the logger once for all tests of the class
   *
   * @throws Exception when the log file cannot be opened
   */
  @BeforeAll
  public static void setUp() throws Exception {
    if (LOGGER == null) {
      LOGGER = Logging.createLogger(TntpSettingsFilesTest.class);
    }
  }

  /** Close the logger after all tests of the class */
  @AfterAll
  public static void tearDown() {
    Logging.closeLogger(LOGGER);
  }

  /** folder for the test files */
  @TempDir
  public Path tempDir;

  /**
   * For each reader, settings made from the file of every key not at its default write that file again, with every
   * key, with the keys differing from the defaults, and when made again from a file without descriptions
   */
  @Test
  public void fileWrittenAgainBySettingsMadeFromIt() throws IOException {
    SettingsYamlAssertionUtils.assertFileWrittenAgainBySettingsMadeFromIt(
        TntpReaderSettingsFactory::createNetworkReaderSettingsFromYaml, everyKeyNotDefaultFile("tntp_network_reader"),
        tempDir);
    SettingsYamlAssertionUtils.assertFileWrittenAgainBySettingsMadeFromIt(
        TntpReaderSettingsFactory::createZoningReaderSettingsFromYaml, everyKeyNotDefaultFile("tntp_zoning_reader"),
        tempDir);
    SettingsYamlAssertionUtils.assertFileWrittenAgainBySettingsMadeFromIt(
        TntpReaderSettingsFactory::createDemandsReaderSettingsFromYaml, everyKeyNotDefaultFile("tntp_demands_reader"),
        tempDir);
  }

  /** For each reader, the settings at their defaults write the file of the global defaults */
  @Test
  public void fileWrittenBySettingsAtTheirDefaults() throws IOException {
    SettingsYamlAssertionUtils.assertFileWrittenBySettingsAtTheirDefaults(
        TntpReaderSettingsFactory::createNetworkReaderSettingsFromYaml, new TntpNetworkReaderSettings(),
        globalDefaultsFile("tntp_network_reader"), tempDir);
    SettingsYamlAssertionUtils.assertFileWrittenBySettingsAtTheirDefaults(
        TntpReaderSettingsFactory::createZoningReaderSettingsFromYaml, new TntpZoningReaderSettings(),
        globalDefaultsFile("tntp_zoning_reader"), tempDir);
    SettingsYamlAssertionUtils.assertFileWrittenBySettingsAtTheirDefaults(
        TntpReaderSettingsFactory::createDemandsReaderSettingsFromYaml, new TntpDemandsReaderSettings(),
        globalDefaultsFile("tntp_demands_reader"), tempDir);
  }

  /**
   * For each reader, settings made from the file of every key not at its default and then reset write every key as the
   * settings at their defaults do
   */
  @Test
  public void resetGivesSettingsAsMadeNew() throws IOException {
    SettingsYamlAssertionUtils.assertResetGivesSettingsAsMadeNew(
        TntpReaderSettingsFactory::createNetworkReaderSettingsFromYaml, TntpNetworkReaderSettings::reset,
        everyKeyNotDefaultFile("tntp_network_reader"), new TntpNetworkReaderSettings(), tempDir);
    SettingsYamlAssertionUtils.assertResetGivesSettingsAsMadeNew(
        TntpReaderSettingsFactory::createZoningReaderSettingsFromYaml, TntpZoningReaderSettings::reset,
        everyKeyNotDefaultFile("tntp_zoning_reader"), new TntpZoningReaderSettings(), tempDir);
    SettingsYamlAssertionUtils.assertResetGivesSettingsAsMadeNew(
        TntpReaderSettingsFactory::createDemandsReaderSettingsFromYaml, TntpDemandsReaderSettings::reset,
        everyKeyNotDefaultFile("tntp_demands_reader"), new TntpDemandsReaderSettings(), tempDir);
  }

  /** A file of another converter's readers is one problem, of its header */
  @Test
  public void fileOfAnotherHeaderRefused() {
    SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.WRONG_HEADER,
        () -> TntpReaderSettingsFactory.createNetworkReaderSettingsFromYaml(
            List.of(SettingsSource.ofText("planitIoReaderSettings: 1\nsyncXmlIdsToIds: true\n"))));
  }

  /** Sources stack in order, the last one giving a key winning */
  @Test
  public void stackedFiles() {
    var settings = TntpReaderSettingsFactory.createNetworkReaderSettingsFromYaml(List.of(
        SettingsSource.ofText(READER_HEADER + "network:\n  swapNodeCoordinates: true\n"),
        SettingsSource.ofText(READER_HEADER + "network:\n  swapNodeCoordinates: false\n")));
    assertFalse(settings.isSwapNodeCoordinates());
  }

  /** A key of the network reader, given in the zoning reader's section, is a problem naming the key */
  @Test
  public void networkKeyRefusedByTheZoningReader() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
        () -> TntpReaderSettingsFactory.createZoningReaderSettingsFromYaml(
            List.of(SettingsSource.ofText(READER_HEADER + "zoning:\n  speedUnits: MILES_H\n"))));
    assertEquals("zoning.speedUnits", problem.getSubject());
  }

  /** A network section, given to the demands reader, is a problem naming the section */
  @Test
  public void networkSectionRefusedByTheDemandsReader() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
        () -> TntpReaderSettingsFactory.createDemandsReaderSettingsFromYaml(
            List.of(SettingsSource.ofText(READER_HEADER + "network:\n  speedUnits: MILES_H\n"))));
    assertEquals("network", problem.getSubject());
  }

  /** The input source is a key of the top level: given in a section, it is a problem naming the key */
  @Test
  public void inputSourceInASectionRefused() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.UNKNOWN_KEY,
        () -> networkSettingsOf("network:\n  inputSource: ChicagoSketch_net.tntp\n"));
    assertEquals("network.inputSource", problem.getSubject());
  }

  /** A source CRS code naming no coordinate reference system is one problem, of that key */
  @Test
  public void unknownSourceCrsRefused() {
    var problem = SettingsYamlAssertionUtils.assertThrowsOneSettingsProblem(SettingsProblemKind.WRONG_TYPE,
        () -> networkSettingsOf("network:\n  sourceCrs: EPSG:999999\n"));
    assertEquals("network.sourceCrs", problem.getSubject());
  }

  /** The network file and the node coordinates file are found next to the settings file naming them */
  @Test
  public void filesFoundNextToTheSettingsFile() throws IOException, URISyntaxException {
    var file = writeFile("chicago/tntp_network.yaml", READER_HEADER + "inputSource: ChicagoSketch_net.tntp\n" +
        "network:\n  nodeCoordinateFile: ChicagoSketch_node.tntp\n");
    var settings =
        TntpReaderSettingsFactory.createNetworkReaderSettingsFromYaml(List.of(SettingsSource.ofFile(file)));

    assertEquals(tempDir.resolve("chicago/ChicagoSketch_net.tntp"), Path.of(settings.getInputSource().toURI()));
    assertEquals(tempDir.resolve("chicago/ChicagoSketch_node.tntp"), Path.of(settings.getNodeCoordinateFile().toURI()));
  }

  /** A file giving no source CRS gives the Cartesian one, and no network file columns the ten standard TNTP columns */
  @Test
  public void defaultsAFileNeedNotGive() {
    var settings = networkSettingsOf("");

    assertEquals(PlanitJtsCrsUtils.CARTESIANCRS, settings.getSourceCrs());
    assertEquals(Map.of(NetworkFileColumnType.UPSTREAM_NODE_ID, 0, NetworkFileColumnType.DOWNSTREAM_NODE_ID, 1,
        NetworkFileColumnType.CAPACITY_PER_LANE, 2, NetworkFileColumnType.LENGTH, 3,
        NetworkFileColumnType.FREE_FLOW_TRAVEL_TIME, 4, NetworkFileColumnType.B, 5, NetworkFileColumnType.POWER, 6,
        NetworkFileColumnType.MAXIMUM_SPEED, 7, NetworkFileColumnType.TOLL, 8, NetworkFileColumnType.LINK_TYPE, 9),
        settings.getNetworkFileColumns());
  }

  /** The demand period is given by its start and its length, each with its unit */
  @Test
  public void demandPeriodFromAFile() {
    var settings = TntpReaderSettingsFactory.createDemandsReaderSettingsFromYaml(List.of(SettingsSource.ofText(
        READER_HEADER + "demands:\n  startTimeSinceMidnight: {value: 8, unit: HOUR}\n" +
            "  timePeriodDuration: {value: 30, unit: MINUTE}\n")));

    assertEquals(DurationWithUnit.of(8, Unit.HOUR), settings.getStartTimeSinceMidnight());
    assertEquals(DurationWithUnit.of(30, Unit.MINUTE), settings.getTimePeriodDuration());
  }
}
