package com.github.marschall.fixedlengthfile;

import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;

public interface ReadableLine {

  int readUnsignedInt(UnsignedFieldDefinition field);

  long readUnsignedLong(UnsignedFieldDefinition field);

  String readTrimmedString(StringFieldDefinition field);

  LocalDate readLocalDate(UnsignedFieldDefinition field);

  LocalTime readLocalTime(UnsignedFieldDefinition field);

  LocalDateTime readLocalDateTime(UnsignedFieldDefinition dateField, UnsignedFieldDefinition timeField);

  BigDecimal readBigDecimal(UnsignedFieldDefinition amountField, UnsignedFieldDefinition exponentField);
  
  // segmented access

  int readUnsignedInt(SegmentFieldDefinition<UnsignedFieldDefinition> field);

  long readUnsignedLong(SegmentFieldDefinition<UnsignedFieldDefinition>  field);

  String readTrimmedString(SegmentFieldDefinition<StringFieldDefinition> field);

  LocalDate readLocalDate(SegmentFieldDefinition<UnsignedFieldDefinition> field);

  LocalTime readLocalTime(SegmentFieldDefinition<UnsignedFieldDefinition> field);

  LocalDateTime readLocalDateTime(SegmentFieldDefinition<UnsignedFieldDefinition> dateField, SegmentFieldDefinition<UnsignedFieldDefinition> timeField);

  BigDecimal readBigDecimal(SegmentFieldDefinition<UnsignedFieldDefinition> amountField, SegmentFieldDefinition<UnsignedFieldDefinition> exponentField);

  SegmentIndicator readSegmentIndicator(StringFieldDefinition field);

  // in char
  int getLength();

  // see java.sql.PreparedStatement#setCharacterStream(int, Reader, int)
  Reader asReader();

}
