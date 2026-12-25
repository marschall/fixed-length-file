package com.github.marschall.fixedlengthfile;

import static java.lang.foreign.ValueLayout.JAVA_BYTE;

import java.lang.foreign.MemorySegment;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;

public final class Latin1MemorySegmentWritableLine extends AbstractWritableLine {

  private MemorySegment segment;

  public Latin1MemorySegmentWritableLine(SegmentOffsets segmentOffsets, MemorySegment segment) {
    super(segmentOffsets);
    this.segment = segment;
  }

  @Override
  public void writeUnsignedInt(UnsignedFieldDefinition field, int value) {
    // RREVIEW other option
    // buffer = toLatin1ByteArray(value);
    // .asSlice(base, padding).fill((byte) '0');
    // MemorySegment.copy(buffer, 0, this.segment, ValueLayout.JAVA_BYTE, base + padding, buffer.length);
    super.writeUnsignedInt(field, value);
  }
  
  @Override
  public void writeString(StringFieldDefinition field, String s) {
    // REVIEW this.segment.setString will add 0 terminator
    super.writeString(field, s);
  }

  @Override
  public void writePaddingString(int offset, int padding) {
    for (int i = 0; i < padding; i++) {
      // .asSlice(base, padding).fill((byte) ' ');
      writeCharAt(offset + i, ' ');
    }
  }
  
  @Override
  public void writePaddingNumber(int offset, int padding) {
    for (int i = 0; i < padding; i++) {
      writeCharAt(offset + i, '0');
    }
  }

  @Override
  void writeCharAt(int index, char c) {
    byte b = (byte) c;
    this.segment.setAtIndex(JAVA_BYTE, index, b);
  }

  private static byte[] toLatin1ByteArray(int i) {
    // REVIEW could be pooled
    int digits = Utils.digits(i);
    byte[] buffer = new byte[digits];
    int remaining = i;
    for (int j = 0; j < digits; j++) {
      int digit = remaining % 10;
      buffer[digits - j - 1] = (byte) ('0' + digit);
      remaining = remaining / 10;
    }
    return buffer;
  }

}
