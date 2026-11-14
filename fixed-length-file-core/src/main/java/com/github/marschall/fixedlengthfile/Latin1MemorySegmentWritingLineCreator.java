package com.github.marschall.fixedlengthfile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Objects;

public final class Latin1MemorySegmentWritingLineCreator
    extends AbstractWritingLineCreator<Latin1MemorySegmentWritingLine> {

  private static final byte CR = 13;
  private static final byte LF = 10;
  
  private final MemorySegmentFactory segmentFactory;

  public Latin1MemorySegmentWritingLineCreator(MemorySegmentFactory segmentFactory) {
    this.segmentFactory = Objects.requireNonNull(segmentFactory, "segmentFactory");
  }

  @Override
  protected Latin1MemorySegmentWritingLine instantiate(SegmentOffsets segmentOffsets, int recordLength) {
    MemorySegment withCrLf;
    try {
      withCrLf = this.segmentFactory.newMemorySegment(recordLength + 2);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    withCrLf.set(ValueLayout.JAVA_BYTE, recordLength, CR);
    withCrLf.set(ValueLayout.JAVA_BYTE, recordLength + 1, LF);
    
    MemorySegment lineSegment = withCrLf.asSlice(0L, recordLength);
    return new Latin1MemorySegmentWritingLine(segmentOffsets, lineSegment);
  }

}
