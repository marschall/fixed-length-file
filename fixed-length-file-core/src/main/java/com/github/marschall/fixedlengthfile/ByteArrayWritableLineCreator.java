package com.github.marschall.fixedlengthfile;

public final class ByteArrayWritableLineCreator extends AbstractWritableLineCreator {

  @Override
  protected ByteArrayWritableLine instantiate(SegmentOffsets segmentOffsets, int recordLength) {
    return new ByteArrayWritableLine(segmentOffsets, recordLength);
  }

}
