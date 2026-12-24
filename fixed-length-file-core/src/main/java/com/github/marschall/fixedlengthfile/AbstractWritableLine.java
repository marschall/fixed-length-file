package com.github.marschall.fixedlengthfile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;

abstract class AbstractWritableLine implements WritableLine, InitializableLine {

  private SegmentOffsets segmentOffsets;

  AbstractWritableLine() {
    this.segmentOffsets = SegmentOffsets.NoSegment.INSTANCE;
  }

  AbstractWritableLine(SegmentOffsets segmentOffsets) {
    this.segmentOffsets = segmentOffsets;
  }

  private int getSegmentStart(SegmentFieldDefinition<?> field) {
    return this.segmentOffsets.getSegmentOffset(field.getSegmentIndex());
  }
  
  // abstract methods

  abstract void writeCharAt(int index, char c);

  // utility methods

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

  private void writeString(int segmentStart, StringFieldDefinition field, String s) {
    int offset = segmentStart + field.getOffset();
    int length = field.getLength();
    if (s != null) {
      for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c > 255) {
          throw new IllegalArgumentException("non-latin 1 character encountered for field " + field);
        }
        writeCharAt(offset + i, c);
      }
    }
    int stringLength = s != null ? s.length() : 0;
    int padding = length - stringLength;
    this.writePaddingString(offset + stringLength, padding);
  }

  private void writeUnsignedInt(int segmentStart, UnsignedFieldDefinition field, int value) {
    int offset = segmentStart + field.getOffset();
    int length = field.getLength();
    int digits = digits(value);
    int padding = length - digits;
    this.writePaddingNumber(offset, padding);
    int remaining = value;
    for (int i = 0; i < digits; i++) {
      int digit = remaining % 10;
      writeCharAt(offset + length - i - 1, (char) ('0' + digit));
      remaining = remaining / 10;
    }
  }

  private void writeUnsignedLong(int segmentStart, UnsignedFieldDefinition field, long value) {
    int offset = segmentStart + field.getOffset();
    int length = field.getLength();
    int digits = digits(value);
    int padding = length - digits;
    writePaddingNumber(offset, padding);
    long remaining = value;
    for (int i = 0; i < digits; i++) {
      int digit = (int) (remaining % 10L);
      writeCharAt(offset + length - i - 1, (char) ('0' + digit));
      remaining = remaining / 10L;
    }
  }

  private void writeLocalDate(int segmentStart, UnsignedFieldDefinition field, LocalDate value) {
    if (value != null) {
      int yyyyMMdd = value.getYear() * 10000 + value.getMonthValue() * 100 + value.getDayOfMonth();
      writeUnsignedInt(segmentStart, field, yyyyMMdd);
    }
    // no need for else as line is initialized
  }

  private void writeLocalTime(int segmentStart, UnsignedFieldDefinition field, LocalTime value) {
    if (value != null) {
      int hhmmss = value.getHour() * 10000 + value.getMinute() * 100 + value.getSecond();
      if (field.getLength() == 8) {
        int hhmmsscc = hhmmss * 100 + value.getNano() / 10_000_000;
        writeUnsignedInt(segmentStart, field, hhmmsscc);
      } else {
        writeUnsignedInt(segmentStart, field, hhmmss);
      } 
    }
    // no need for else as line is initialized
  }

  private void writeLocalDateTime(int segmentStart, UnsignedFieldDefinition dateField, UnsignedFieldDefinition timeField, LocalDateTime value) {
    writeLocalDate(segmentStart, dateField, value.toLocalDate());
    writeLocalTime(segmentStart, timeField, value.toLocalTime());
  }

  private void writeBigDecimal(int segmentStart, UnsignedFieldDefinition amountField, UnsignedFieldDefinition exponentField,
      BigDecimal value, int scale) {
    BigDecimal fieldValue = value.movePointRight(scale);
    if (amountField.getLength() <= 9) {
      writeUnsignedInt(segmentStart, amountField, fieldValue.intValueExact());
    } else {
      writeUnsignedLong(segmentStart, amountField, fieldValue.longValueExact());
    }
    writeUnsignedInt(segmentStart, exponentField, scale);
  }

  // public methods

  @Override
  public void writeUnsignedInt(UnsignedFieldDefinition field, int value) {
    writeUnsignedInt(0, field, value);
  }

  @Override
  public void writeUnsignedLong(UnsignedFieldDefinition field, long value) {
    writeUnsignedLong(0, field, value);
  }

  @Override
  public void writeString(StringFieldDefinition field, String s) {
    writeString(0, field, s);
  }

  @Override
  public void writeSegmentIndicator(StringFieldDefinition field, SegmentIndicator indicator) {
    int offset = field.getOffset();
    char c = indicator.getValue();
    writeCharAt(offset, c);
  }
  
  // high level public methods

  @Override
  public void writeLocalDate(UnsignedFieldDefinition field, LocalDate value) {
    writeLocalDate(0, field, value);
  }

  @Override
  public void writeLocalTime(UnsignedFieldDefinition field, LocalTime value) {
    writeLocalTime(0, field, value);
  }

  @Override
  public void writeLocalDateTime(UnsignedFieldDefinition dateField, UnsignedFieldDefinition timeField, LocalDateTime value) {
    writeLocalDateTime(0, dateField, timeField, value);
  }

  @Override
  public void writeBigDecimal(UnsignedFieldDefinition amountField, UnsignedFieldDefinition exponentField,
      BigDecimal value, int scale) {
    writeBigDecimal(0, amountField, exponentField, value, scale);
  }
  
   // segment methods

  @Override
  public void writeString(SegmentFieldDefinition<StringFieldDefinition> field, String s) {
    writeString(getSegmentStart(field), field.getDelegate(), s);
  }

  @Override
  public void writeUnsignedInt(SegmentFieldDefinition<UnsignedFieldDefinition> field, int value) {
    writeUnsignedInt(getSegmentStart(field), field.getDelegate(), value);
  }

  @Override
  public void writeUnsignedLong(SegmentFieldDefinition<UnsignedFieldDefinition> field, long value) {
    writeUnsignedLong(getSegmentStart(field), field.getDelegate(), value);
    
  }

  @Override
  public void writeLocalDate(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalDate value) {
    writeLocalDate(getSegmentStart(field), field.getDelegate(), value);
  }

  @Override
  public void writeLocalTime(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalTime value) {
    writeLocalTime(getSegmentStart(field), field.getDelegate(), value);
  }

  @Override
  public void writeLocalDateTime(SegmentFieldDefinition<UnsignedFieldDefinition> dateField,
      SegmentFieldDefinition<UnsignedFieldDefinition> timeField, LocalDateTime value) {
    if (dateField.getSegmentIndex() == timeField.getSegmentIndex()) {
      writeLocalDateTime(getSegmentStart(dateField), dateField.getDelegate(), timeField.getDelegate(), value);
    } else {
      writeLocalDate(getSegmentStart(dateField), dateField.getDelegate(), value.toLocalDate());
      writeLocalTime(getSegmentStart(timeField), timeField.getDelegate(), value.toLocalTime());
    }
  }

  @Override
  public void writeBigDecimal(SegmentFieldDefinition<UnsignedFieldDefinition> amountField,
      SegmentFieldDefinition<UnsignedFieldDefinition> exponentField, BigDecimal value, int scale) {
    if (amountField.getSegmentIndex() != exponentField.getSegmentIndex()) {
      throw new IllegalArgumentException("amount and expontent field must be in same segment"
          + " amount field " + amountField + " exponent field " + exponentField);
    }
    writeBigDecimal(getSegmentStart(amountField), amountField.getDelegate(), exponentField.getDelegate(), value, scale);
  }

}
