package com.github.marschall.fixedlengthfile;

public final class CharArrayWritableLineCreator extends AbstractWritableLineCreator {

  @Override
  protected CharArrayWritableLine instantiate(SegmentOffsets segmentOffsets, int recordLength) {
    return new CharArrayWritableLine(segmentOffsets, recordLength);
  }

}
