package com.github.marschall.fixedlengthfile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

public final class MapWritableLine implements WritableLine {

  private final RecordDefinition recordDefinition;

  private final Map<FieldDefinition, Object> values;

  public MapWritableLine(RecordDefinition recordDefinition) {
    this.recordDefinition = recordDefinition;
    this.values = new HashMap<>();
  }

  @Override
  public void writeUnsignedInt(UnsignedFieldDefinition field, int value) {
    assertValue(field, value);
    this.values.put(field, value);
  }

  @Override
  public void writeUnsignedLong(UnsignedFieldDefinition field, long value) {
    assertValue(field, value);
    this.values.put(field, value);
  }

  @Override
  public void writeString(StringFieldDefinition field, String value) {
    assertValue(field, value);
    this.values.put(field, Objects.requireNonNullElse(value, ""));
  }

  @Override
  public void writeSegmentIndicator(StringFieldDefinition field, SegmentIndicator indicator) {
    this.values.put(field, Character.toString(indicator.getValue()));
  }

  @Override
  public void writeLocalDate(UnsignedFieldDefinition field, LocalDate value) {
    this.values.put(field, dateToInteger(value));
  }

  private static Integer dateToInteger(LocalDate value) {
    if (value == null) {
      return 0;
    }
    return value.getYear() * 10000
        + value.getMonthValue() * 100
        + value.getDayOfMonth();
  }

  @Override
  public void writeLocalTime(UnsignedFieldDefinition field, LocalTime value) {
    this.values.put(field, timeToInteger(field, value));
  }

  private static Integer timeToInteger(UnsignedFieldDefinition field, LocalTime value) {
    if (value == null) {
      return 0;
    }
    return switch (field.getLength()) {
      case 6 -> timeToInteger6(value);
      case 8 -> timeToInteger8(value);
      default -> throw new IllegalArgumentException("unsupported field length");
    };
  }

  private static Integer timeToInteger6(LocalTime value) {
    return value.getHour() * 10000
        + value.getMinute() * 100
        + value.getSecond();
  }
  
  private static Integer timeToInteger8(LocalTime value) {
    return value.getHour() * 1000000
        + value.getMinute() * 10000
        + value.getSecond() * 100
        + value.getNano() / 10_000_000;
  }

  @Override
  public void writeLocalDateTime(UnsignedFieldDefinition dateField, UnsignedFieldDefinition timeField,
      LocalDateTime value) {
    if (value != null) {
      this.writeLocalDate(dateField, value.toLocalDate());
      this.writeLocalTime(timeField, value.toLocalTime());
    } else {
      this.writeLocalDate(dateField, null);
      this.writeLocalTime(timeField, null);
    }
  }

  @Override
  public void writeBigDecimal(UnsignedFieldDefinition amountField, UnsignedFieldDefinition exponentField,
      BigDecimal value, int scale) {
    
    boolean isInteger = isInteger(amountField);
    if (value != null) {
      BigDecimal fieldValue = value.movePointRight(scale);
      if (isInteger) {
        writeUnsignedInt(amountField, fieldValue.intValueExact());
      } else {
        writeUnsignedLong(amountField, fieldValue.longValueExact());
      }
    } else if (isInteger) {
      writeUnsignedInt(amountField, 0);
    } else {
      writeUnsignedLong(amountField, 0L);
    }
    writeUnsignedInt(exponentField, scale);
  }

  private void assertValue(UnsignedFieldDefinition field, int value) {
    if (value < 0) {
      throw new IllegalArgumentException("negative values for field " + field + " not supported, was " + value);
    }
    if (AbstractWritableLine.digits(value) > field.getLength()) {
      throw new IllegalArgumentException("value " + value + " too large for field " + field);
    }
  }

  private void assertValue(SegmentFieldDefinition<UnsignedFieldDefinition> field, int value) {
    assertValue(field.getDelegate(), value);
  }

  private void assertValue(UnsignedFieldDefinition field, long value) {
    if (value < 0L) {
      throw new IllegalArgumentException("negative values for field " + field + " not supported, was " + value);
    }
    if (AbstractWritableLine.digits(value) > field.getLength()) {
      throw new IllegalArgumentException("value " + value + " too large for field " + field);
    }
  }

  private void assertValue(SegmentFieldDefinition<UnsignedFieldDefinition> field, long value) {
    assertValue(field.getDelegate(), value);
  }

  private void assertValue(StringFieldDefinition field, String value) {
    if (value != null && value.length() > field.getLength()) {
      throw new IllegalArgumentException("value '" + value + "' too large for field: " + field);
    }
  }
  private void assertValue(SegmentFieldDefinition<StringFieldDefinition> field, String value) {
    assertValue(field.getDelegate(), value);
  }

  private void assertSegmentPresent(SegmentFieldDefinition<?> field) {
    if (!(this.recordDefinition instanceof SegmentedRecordDefinition segmentedRecordDefinition)) {
      throw new IllegalStateException("non-segmented record");
    }
    SegmentDefinition segmentDefinition = segmentedRecordDefinition.getSegmentDefinitions().get(field.getSegmentIndex());
    Object segmentIndicator = this.values.get(segmentDefinition.getSegmentIndicatorField());
    if (segmentIndicator == null || !segmentIndicator.equals(Character.toString(SegmentIndicator.PRESENT_VALUE))) {
      throw new IllegalStateException("Segment " + segmentDefinition + " not present");
    }
  }

  @Override
  public void writeUnsignedInt(SegmentFieldDefinition<UnsignedFieldDefinition> field, int value) {
    assertSegmentPresent(field);
    assertValue(field, value);
    this.values.put(field, value);
  }

  @Override
  public void writeUnsignedLong(SegmentFieldDefinition<UnsignedFieldDefinition> field, long value) {
    assertSegmentPresent(field);
    assertValue(field, value);
    this.values.put(field, value);
  }

  @Override
  public void writeString(SegmentFieldDefinition<StringFieldDefinition> field, String value) {
    assertSegmentPresent(field);
    assertValue(field, value);
    this.values.put(field, Objects.requireNonNullElse(value, ""));
  }

  @Override
  public void writeLocalDate(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalDate value) {
    assertSegmentPresent(field);
    this.values.put(field, dateToInteger(value));
  }

  @Override
  public void writeLocalTime(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalTime value) {
    assertSegmentPresent(field);
    this.values.put(field, timeToInteger(field.getDelegate(), value));
  }

  @Override
  public void writeLocalDateTime(SegmentFieldDefinition<UnsignedFieldDefinition> dateField,
      SegmentFieldDefinition<UnsignedFieldDefinition> timeField, LocalDateTime value) {
    assertSegmentPresent(dateField);
    assertSegmentPresent(timeField);
    if (value != null) {
      this.writeLocalDate(dateField, value.toLocalDate());
      this.writeLocalTime(timeField, value.toLocalTime());
    } else {
      this.writeLocalDate(dateField, null);
      this.writeLocalTime(timeField, null);
    }
  }

  @Override
  public void writeBigDecimal(SegmentFieldDefinition<UnsignedFieldDefinition> amountField,
      SegmentFieldDefinition<UnsignedFieldDefinition> exponentField, BigDecimal value, int scale) {
    assertSegmentPresent(amountField);
    assertSegmentPresent(exponentField);
    boolean isInteger = isInteger(amountField);
    if (value != null) {
      BigDecimal fieldValue = value.movePointRight(scale);
      if (isInteger) {
        writeUnsignedInt(amountField, fieldValue.intValueExact());
      } else {
        writeUnsignedLong(amountField, fieldValue.longValueExact());
      }
    } else if (isInteger) {
      writeUnsignedInt(amountField, 0);
    } else {
      writeUnsignedLong(amountField, 0L);
    }
    writeUnsignedInt(exponentField, scale);
    
  }

  private static boolean isInteger(SegmentFieldDefinition<UnsignedFieldDefinition> field) {
    return isInteger(field.getDelegate());
  }
  
  private static boolean isInteger(UnsignedFieldDefinition field) {
    return field.getLength() <= 9;
  }

  public Map<FieldDefinition, Object> getValues() {
    return Map.copyOf(this.values);
  }

}
