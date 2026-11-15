package com.github.marschall.fixedlengthfile;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Objects;

public final class FileChannelOutput implements AutoCloseable {

  private final MemorySegment[] segments;
  private final ByteBuffer[] buffers;
  private int usedBuffers;
  private final FileChannel cannel;
  private final int bufferSize;

  public FileChannelOutput(int bufferCount, int bufferSize, FileChannel cannel, Arena arena) {
    this.bufferSize = bufferSize;
    this.cannel = Objects.requireNonNull(cannel, "cannel");
    if (bufferCount < 0) {
      throw new IllegalArgumentException("buffer count must be positive");
    }
    if (bufferSize < 0) {
      throw new IllegalArgumentException("buffer bufferSize must be positive");
    }
    this.segments = new MemorySegment[bufferCount];
    this.buffers = new ByteBuffer[bufferCount];
    for (int i = 0; i < bufferCount; i++) {
      MemorySegment segment = arena.allocate(bufferSize);
      this.segments[i] = segment;
      this.buffers[i] = segment.asByteBuffer();
    }
    this.usedBuffers = 0;
  }
  
  public MemorySegment getMemorySegment(int size) throws IOException {
    if (this.usedBuffers == this.segments.length) {
      this.flushNoForce();
    }
    if (size <= 0L) {
      throw new IllegalArgumentException("size must be positive");
    }
    if (size > this.bufferSize) {
      throw new IllegalArgumentException("maximum buffer size exceeded");
    }
    int segmentIndex = this.usedBuffers;
    MemorySegment segment = this.segments[segmentIndex];
    ByteBuffer buffer = this.buffers[segmentIndex];
    buffer.position(0);
    buffer.limit(size);
    this.usedBuffers += 1;
    return segment;
  }

  private void flushNoForce() throws IOException {
    long toWrite = getByteCountToWrite();
    if (toWrite == 0L) {
      return;
    }
    long written = this.cannel.write(this.buffers, 0, this.usedBuffers);
    while (written < toWrite) {
      written += this.cannel.write(this.buffers, 0, this.usedBuffers);
    }
    this.usedBuffers = 0;
  }

  public void flush() throws IOException {
    this.flushNoForce();
    this.cannel.force(false);
  }

  private long getByteCountToWrite() {
    long toWrite = 0L;
    for (int i = 0; i < this.usedBuffers; i++) {
      toWrite += this.buffers[i].remaining();
    }
    return toWrite;
  }
  
  @Override
  public void close() throws IOException {
    // segments and buffers are released by arena
    this.flush();
  }

}
