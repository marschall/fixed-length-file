package com.github.marschall.fixedlengthfile.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.core.io.FileSystemResource;

import com.github.marschall.fixedlengthfile.FileDefinitionRepository;
import com.github.marschall.fixedlengthfile.RepositoryFixedLengthFileParser;
import com.github.marschall.fixedlengthfile.StatefulFixedLengthFile;
import com.github.marschall.fixedlengthfile.StatefulFixedLengthFile.LineLocator;
import com.github.marschall.fixedlengthfile.configuration.parser.FixedLengthFileWriter300;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition300;

class FixedLengthItemWriterTests {
  
  private FixedLengthItemWriter<Object> itemWriter;

  @BeforeEach
  void setUp() {
    this.itemWriter = new FixedLengthItemWriter<>(new FixedLengthFileWriter300());
  }

  @Test
  void write(@TempDir Path directory) throws IOException {
    // arrange
    int recordCount = 1000;
    var executionContext = new ExecutionContext();
    Path output = directory.resolve("output.txt");
    this.itemWriter.setResource(new FileSystemResource(output));
    List<Object> items = Collections.nCopies(recordCount, new Object());
    
    // act
    this.itemWriter.open(executionContext);
    this.itemWriter.write(new Chunk<>(items));
    this.itemWriter.close();
    
    // assert
    RepositoryFixedLengthFileParser parser = new RepositoryFixedLengthFileParser(FileDefinitionRepository.builder()
        .addVariantFileDefinition(InterfaceDefinition300.definition())
        .build());
    try (Arena arena = Arena.ofConfined()) {
      StatefulFixedLengthFile file = parser.parseFile(output, arena);
      List<LineLocator> locators = file.preparseFile("D1");
      assertThat(locators).hasSize(recordCount);
    }
  }

}
