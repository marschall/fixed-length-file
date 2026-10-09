package com.github.marschall.fixedlengthfile.configuration.parser;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.github.marschall.fixedlengthfile.configuration.parser.ConfigurationGenerator.SegmentIndicatorFieldIdStrategy;

class ConfigurationGeneratorTests {

  @Test
  void generateTo() throws Exception {
    var interfaceVersion = InterfaceVersion.parse("2.67.0");
    Path referenceFile = Helper.findFileIn(Paths.get("src/test/resources/reference"), "2670", "xml");
    assertNotNull(referenceFile);
    ConfigurationGenerator generator = new ConfigurationGenerator(Set.of("KT11A", "KT11C", "KT18E",
        "KT25O", "KT27E",
        "KT32A", "KT32D", "KT32E", "KT33B", "KT33E", "KT33G", "KT33H", "KT33K",
        "KT43D", "KT46A", "KT47A", "KT49N", "KT49U", "KT49V",
        "KT50K", "KT50M", "KT51A", "KT51B", "KT51F", "KT55B", "KT55C", "KT55D", "KT56D", "KT56F", "KT58B", "KT58C", "KT58E", "KT58F",
        "KT60A", "KT62F", "KT62H", "KT62I", "KT65A", "KT65B",
        "KT128"));
    generator.generateTo(interfaceVersion, Set.of("HD", "KT", "TR"), referenceFile, Paths.get("src/main/java"), "com.github.marschall.fixedlengthfile.configuration.parser");
  }

  @Test
  void generateVariant() throws Exception {
    var interfaceVersion = InterfaceVersion.parse("3.0.0");
    Path referenceFile = Helper.findFileIn(Paths.get("src/test/resources/reference"), "3006",  "xml");
    assertNotNull(referenceFile);
    ConfigurationGenerator generator = new ConfigurationGenerator(hardCodedFieldIds());
    generator.generateTo(interfaceVersion, Set.of("HD", "D1", "D3", "TR"), referenceFile, Paths.get("src/main/java"), "com.github.marschall.fixedlengthfile.configuration.parser");
  }

  private static SegmentIndicatorFieldIdStrategy hardCodedFieldIds() {
    return _ -> List.of("D50", "D52", "D51", "D53");
  }

}
