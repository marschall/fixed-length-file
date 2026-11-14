package com.github.marschall.fixedlengthfile.configuration.parser;

import java.io.IOException;
import java.util.Objects;

import com.github.marschall.fixedlengthfile.FileChannelOutput;

public class FileGenerator implements AutoCloseable {
  
  private final FileChannelOutput output;

  public FileGenerator(FileChannelOutput output) {
    this.output = Objects.requireNonNull(output, "output");
  }

  @Override
  public void close() throws IOException {
    this.output.close();
  }

}
