package com.github.marschall.fixedlengthfile.batch;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.TRUNCATE_EXISTING;
import static java.nio.file.StandardOpenOption.WRITE;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.nio.channels.FileChannel;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.file.ResourceAwareItemWriterItemStream;
import org.springframework.core.io.WritableResource;

import com.github.marschall.fixedlengthfile.FileChannelOutput;
import com.github.marschall.fixedlengthfile.Latin1MemorySegmentWritingLineCreator;
import com.github.marschall.fixedlengthfile.WritingLineCreator;
import com.github.marschall.fixedlengthfile.configuration.parser.FixedLengthFileWriter;

public class FixedLengthItemWriter<T> implements ResourceAwareItemWriterItemStream<T> {

  private WritableResource resource;
  private Arena arena;
  private final FixedLengthFileWriter<T> fileWriter;
  private FileChannelOutput output;
  private WritingLineCreator lineCreator;

  public FixedLengthItemWriter(FixedLengthFileWriter<T> fileWriter) {
    this.fileWriter = fileWriter;
  }

  @Override
  public void write(Chunk<? extends T> chunk) throws Exception {
    this.fileWriter.writeItems(this.lineCreator, chunk.getItems());
  }

  @Override
  public void open(ExecutionContext executionContext) throws ItemStreamException {
    this.arena = Arena.ofConfined();
    this.output = this.createOutput();
    this.lineCreator = new Latin1MemorySegmentWritingLineCreator(this.output::getMemorySegment);
    this.fileWriter.open(this.lineCreator);
  }

  private FileChannelOutput createOutput() {
    try {
      return new FileChannelOutput(16, 4096, FileChannel.open(this.resource.getFilePath(), CREATE, WRITE, TRUNCATE_EXISTING), this.arena);
    } catch (IOException e) {
      throw new ItemStreamException("could not open output file", e);
    }
  }

  @Override
  public void setResource(WritableResource resource) {
    this.resource = resource;
  }

  @Override
  public void close() throws ItemStreamException {
    try {
      this.fileWriter.close(this.lineCreator);
      this.output.close();
    } catch (IOException e) {
      throw new ItemStreamException("could not close or flush file", e);
    } finally {
      this.arena.close();
    }
  }

}
