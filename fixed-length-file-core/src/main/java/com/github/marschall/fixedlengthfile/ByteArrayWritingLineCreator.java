package com.github.marschall.fixedlengthfile;

public final class ByteArrayWritingLineCreator extends AbstractWritingLineCreator {

  @Override
  protected ByteArrayWritingLine instantiate(SegmentOffsets segmentOffsets, int recordLength) {
    return new ByteArrayWritingLine(segmentOffsets, recordLength);
  }

}
