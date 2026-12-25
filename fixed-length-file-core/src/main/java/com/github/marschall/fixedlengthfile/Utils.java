package com.github.marschall.fixedlengthfile;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;

final class Utils {

  private Utils() {
    throw new AssertionError("not instantiable");
  }

  static short toPositiveShortExact(int i) {
    if ((i & 0xFFFF_8000) != 0) {
      throw new IllegalArgumentException();
    }
    return (short) i;
  }

  static boolean fitsIntoInteger(SegmentFieldDefinition<UnsignedFieldDefinition> field) {
    return Utils.fitsIntoInteger(field.getDelegate());
  }

  static boolean fitsIntoInteger(UnsignedFieldDefinition field) {
    return field.getLength() <= 9;
  }

  static int digits(int i) {
    if (i < 0) {
      throw new IllegalArgumentException("value must be positive");
    }
    int p = 10;
    for (int j = 1; j < 10; j++) {
      if (i < p) {
        return j;
      }
      p = 10 * p;
    }
    return 10;
  }

  static int digits(long l) {
    if (l < 0) {
      throw new IllegalArgumentException("value must be positive");
    }
    long p = 10L;
    for (int j = 1; j < 19; j++) {
      if (l < p) {
        return j;
      }
      p = 10 * p;
    }
    return 19;
  }

}
