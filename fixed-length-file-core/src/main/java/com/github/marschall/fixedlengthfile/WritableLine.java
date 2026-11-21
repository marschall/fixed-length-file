package com.github.marschall.fixedlengthfile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;

public interface WritableLine {

  void writeUnsignedInt(UnsignedFieldDefinition field, int value);

  void writeUnsignedLong(UnsignedFieldDefinition field, long value);

  void writeString(StringFieldDefinition field, String s);

  void writeSegmentIndicator(StringFieldDefinition field, SegmentIndicator indicator);
  
  // high level methods

  void writeLocalDate(UnsignedFieldDefinition field, LocalDate value);

  void writeLocalTime(UnsignedFieldDefinition field, LocalTime value);

  void writeLocalDateTime(UnsignedFieldDefinition dateField, UnsignedFieldDefinition timeField, LocalDateTime value);

  void writeBigDecimal(UnsignedFieldDefinition amountField, UnsignedFieldDefinition exponentField, BigDecimal value, int scale);
  
  // segment based methods

  void writeUnsignedInt(SegmentFieldDefinition<UnsignedFieldDefinition> field, int value);

  void writeUnsignedLong(SegmentFieldDefinition<UnsignedFieldDefinition> field, long value);

  void writeString(SegmentFieldDefinition<StringFieldDefinition> field, String s);
  
  // high level segment methods

  void writeLocalDate(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalDate value);

  void writeLocalTime(SegmentFieldDefinition<UnsignedFieldDefinition> field, LocalTime value);

  void writeLocalDateTime(SegmentFieldDefinition<UnsignedFieldDefinition> dateField, SegmentFieldDefinition<UnsignedFieldDefinition> timeField, LocalDateTime value);

  void writeBigDecimal(SegmentFieldDefinition<UnsignedFieldDefinition> amountField, SegmentFieldDefinition<UnsignedFieldDefinition> exponentField, BigDecimal value, int scale);

}
