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
    this.values.put(field, value);
  }

  @Override
  public void writeUnsignedLong(UnsignedFieldDefinition field, long value) {
    this.values.put(field, value);
  }

  @Override
  public void writeString(StringFieldDefinition field, String value) {
    this.values.put(field, Objects.requireNonNullElse(value, ""));
  }

  @Override
  public void writeSegmentIndicator(StringFieldDefinition field, SegmentIndicator indicator) {
    this.segmentIndicators.put(field, indicator);
    this.values.put(field, Character.toString(indicator.getValue()));
  }

  @Override
  public void writeLocalDate(UnsignedFieldDefinition field, LocalDate value) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void writeLocalTime(UnsignedFieldDefinition field, LocalTime value) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void writeLocalDateTime(UnsignedFieldDefinition dateField, UnsignedFieldDefinition timeField,
      LocalDateTime value) {
    // TODO Auto-generated method stub
    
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
    this.values.put(field, value);
  }

  @Override
  public void writeUnsignedLong(SegmentFieldDefinition<UnsignedFieldDefinition> field, long value) {
    this.values.put(field, value);
  }

  @Override
  public void writeString(SegmentFieldDefinition<StringFieldDefinition> field, String value) {
    this.values.put(field, Objects.requireNonNullElse(value, ""));
  }

  @Override
  public void writeLocalDate(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalDate value) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void writeLocalTime(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalTime value) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void writeLocalDateTime(SegmentFieldDefinition<UnsignedFieldDefinition> dateField,
      SegmentFieldDefinition<UnsignedFieldDefinition> timeField, LocalDateTime value) {
    // TODO Auto-generated method stub
    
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
