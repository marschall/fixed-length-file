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

public final class MapWritableLine implements WritableLine {
  
  private final Map<FieldDefinition, Object> values;
  
  private final Map<StringFieldDefinition, SegmentIndicator> segmentIndicators;
  
  public MapWritableLine() {
    this.values = new HashMap<>();
    this.segmentIndicators = new HashMap<>();
  }

  @Override
  public void writeUnsignedInt(UnsignedFieldDefinition field, int value) {
    if (value < 0) {
      throw new IllegalArgumentException("negative values not supported");
    }
    this.values.put(field, value);
  }

  @Override
  public void writeUnsignedLong(UnsignedFieldDefinition field, long value) {
    if (value < 0) {
      throw new IllegalArgumentException("negative values not supported");
    }
    this.values.put(field, value);
  }

  @Override
  public void writeString(StringFieldDefinition field, String value) {
    if (value != null && value.length() > field.getLength()) {
      throw new IllegalArgumentException("value too large");
    }
    this.values.put(field, Objects.requireNonNullElse(value, ""));
  }

  @Override
  public void writeSegmentIndicator(StringFieldDefinition field, SegmentIndicator indicator) {
    this.segmentIndicators.put(field, indicator);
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
    if (value == null) {
      return 0;
    }
    return value.getHour() * 10000
        + value.getMinute() * 100
        + value.getSecond();
  }
  
  private static Integer timeToInteger8(LocalTime value) {
    if (value == null) {
      return 0;
    }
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
    BigDecimal fieldValue = value.movePointRight(scale);
    if (amountField.getLength() <= 9) {
      writeUnsignedInt(amountField, fieldValue.intValueExact());
    } else {
      writeUnsignedLong(amountField, fieldValue.longValueExact());
    }
    writeUnsignedInt(exponentField, scale);
  }

  @Override
  public void writeUnsignedInt(SegmentFieldDefinition<UnsignedFieldDefinition> field, int value) {
    if (value < 0) {
      throw new IllegalArgumentException("negative values not supported");
    }
    this.values.put(field, value);
  }

  @Override
  public void writeUnsignedLong(SegmentFieldDefinition<UnsignedFieldDefinition> field, long value) {
    if (value < 0) {
      throw new IllegalArgumentException("negative values not supported");
    }
    this.values.put(field, value);
  }

  @Override
  public void writeString(SegmentFieldDefinition<StringFieldDefinition> field, String value) {
    if (value != null && value.length() > field.getLength()) {
      throw new IllegalArgumentException("value too large");
    }
    this.values.put(field, Objects.requireNonNullElse(value, ""));
  }

  @Override
  public void writeLocalDate(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalDate value) {
    this.values.put(field, dateToInteger(value));
  }

  @Override
  public void writeLocalTime(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalTime value) {
    this.values.put(field, timeToInteger(field.getDelegate(), value));
  }

  @Override
  public void writeLocalDateTime(SegmentFieldDefinition<UnsignedFieldDefinition> dateField,
      SegmentFieldDefinition<UnsignedFieldDefinition> timeField, LocalDateTime value) {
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
    BigDecimal fieldValue = value.movePointRight(scale);
    if (amountField.getLength() <= 9) {
      writeUnsignedInt(amountField, fieldValue.intValueExact());
    } else {
      writeUnsignedLong(amountField, fieldValue.longValueExact());
    }
    writeUnsignedInt(exponentField, scale);
    
  }

  public Map<FieldDefinition, Object> getValues() {
    return Map.copyOf(this.values);
  }


}
