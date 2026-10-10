package com.github.marschall.fixedlengthfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

sealed interface SegmentOffsets {

  static final int SEGMENT_NOT_PRESENT = -1;
  static final int SEGMENT_IS_SPACES = -2;

  int getSegmentOffset(int segmentIndex);
  
  List<SegmentIndicator> toSegmentIndicators();

  // TODO boolean counts towards record length

  static final class NoSegment implements SegmentOffsets {
    // equals and hashCode from Object

    static final SegmentOffsets INSTANCE = new NoSegment();

    private NoSegment() {
      super();
    }

    @Override
    public int getSegmentOffset(int segmentIndex) {
      throw new UnsupportedOperationException("not segmented record");
    }

    @Override
    public List<SegmentIndicator> toSegmentIndicators() {
      return List.of();
    }

    @Override
    public String toString() {
      return "NoSegments";
    }

  }

  static final class ArrayBasedSegmentOffsets implements SegmentOffsets {

    private final short[] segmentOffsets;

    ArrayBasedSegmentOffsets(int segmentCount) {
      this.segmentOffsets = new short[segmentCount];
    }

    void setSegmentOffset(int segmentIndex, int segmentLength) {
      if (segmentIndex > Short.MAX_VALUE) {
        throw new IllegalArgumentException();
      }
      this.segmentOffsets[segmentIndex] = (short) segmentLength;
    }

    void setSegmentNotPresent(int segmentIndex) {
      this.segmentOffsets[segmentIndex] = SEGMENT_NOT_PRESENT;
    }

    void setSegmentIsSpaces(int segmentIndex) {
      this.segmentOffsets[segmentIndex] = SEGMENT_IS_SPACES;
    }

    @Override
    public List<SegmentIndicator> toSegmentIndicators() {
      List<SegmentIndicator> segmentIndicators = new ArrayList<>(this.segmentOffsets.length);
      for (short offset : this.segmentOffsets) {
        SegmentIndicator segmentIndicator;
        if (offset == SEGMENT_NOT_PRESENT) {
          segmentIndicator = SegmentIndicator.ABSENT;
        } else if (offset == SEGMENT_IS_SPACES) {
          segmentIndicator = SegmentIndicator.SPACES;
        } else {
          segmentIndicator = SegmentIndicator.PRESENT;
        }
        segmentIndicators.add(segmentIndicator);
      }
      return segmentIndicators;
    }

    @Override
    public int getSegmentOffset(int segmentIndex) {
      return this.segmentOffsets[segmentIndex];
    }

    @Override
    public String toString() {
      return Arrays.toString(this.segmentOffsets);
    }

    @Override
    public int hashCode() {
      return Arrays.hashCode(this.segmentOffsets);
    }

    @Override
    public boolean equals(Object obj) {
      if (obj == this) {
        return true;
      }
      if (!(obj instanceof ArrayBasedSegmentOffsets other)) {
        return false;
      }
      return Arrays.equals(this.segmentOffsets, other.segmentOffsets);
    }
  }

}
