package com.github.marschall.fixedlengthfile.configuration.parser;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.TRUNCATE_EXISTING;
import static java.nio.file.StandardOpenOption.WRITE;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import com.github.marschall.fixedlengthfile.FileChannelOutput;
import com.github.marschall.fixedlengthfile.Latin1MemorySegmentWritableLineCreator;

public final class EmptyFileWriter {

  public void generateFile(Path output, int lineCount,
      FixedLengthFileWriter<Object> writer) throws IOException {
    try (var arena = Arena.ofConfined();
         var fileChannel = FileChannel.open(output, CREATE, WRITE, TRUNCATE_EXISTING);
         var fileChannelOutput = new FileChannelOutput(16, 4096, fileChannel, arena)) {

      var writableLineCreator = new Latin1MemorySegmentWritableLineCreator(fileChannelOutput::getMemorySegment);

      writer.open(writableLineCreator);

      List<Object> items = Collections.nCopies(lineCount, new Object());
      writer.writeItems(writableLineCreator, items);

      writer.close(writableLineCreator);

    }
  }

}
