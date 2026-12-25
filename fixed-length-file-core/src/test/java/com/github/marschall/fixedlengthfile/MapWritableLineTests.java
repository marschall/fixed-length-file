package com.github.marschall.fixedlengthfile;

import static org.assertj.core.api.Assertions.entry;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition.TrimmedStringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

class MapWritableLineTests {

  static final class R {

    static final StringFieldDefinition TYPE;
    static final StringFieldDefinition FIELD1;
    static final StringFieldDefinition FIELD2;
    static final StringFieldDefinition FIELD3;
    static final UnsignedFieldDefinition FIELD6;
    static final UnsignedFieldDefinition FIELD7;

    static {
      FieldBuilder builder = new FieldBuilder();
      TYPE = builder.buildTrimmedStringField("TYPE", 1);
      FIELD1 = builder.buildTrimmedStringField("FIELD-1", 6);
      FIELD2 = builder.buildTrimmedStringField("FIELD-2", 6);
      FIELD3 = builder.buildTrimmedStringField("FIELD-3", 6);
      FIELD6 = builder.buildUnsignedField("FIELD-6", 2);
      FIELD7 = builder.buildUnsignedField("FIELD-7", 2);
    }

    static FixedLengthRecordDefinition definition() {
      return new FixedLengthRecordDefinition("R", List.of(TYPE, FIELD1, FIELD2, FIELD3, FIELD6, FIELD7));
    }

  }

  static final class S {

    static final StringFieldDefinition TYPE;
    static final StringFieldDefinition SEGMENT_INDICATOR;

    static {
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      SEGMENT_INDICATOR = new TrimmedStringFieldDefinition("SI1", 1, TYPE.getOffset() + TYPE.getLength());
    }

    static class Segment1 {

      static final SegmentFieldDefinition<StringFieldDefinition> FIELD1;
      static final SegmentFieldDefinition<StringFieldDefinition> FIELD2;
      static final SegmentFieldDefinition<StringFieldDefinition> FIELD3;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> FIELD6;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> FIELD7;

      static {
        SegmentedFieldBuilder builder = new SegmentedFieldBuilder();
        FIELD1 = builder.buildTrimmedStringField("FIELD-1", 6);
        FIELD2 = builder.buildTrimmedStringField("FIELD-2", 6);
        FIELD3 = builder.buildTrimmedStringField("FIELD-3", 6);
        FIELD6 = builder.buildUnsignedField("FIELD-6", 2);
        FIELD7 = builder.buildUnsignedField("FIELD-7", 2);
      }

      static RecordDefinition.SegmentDefinition definition() {
        return new RecordDefinition.SegmentDefinition(0, S.SEGMENT_INDICATOR, List.of(FIELD1, FIELD2, FIELD3, FIELD6, FIELD7));
      }
    }

    static SegmentedRecordDefinition definition() {
      return new SegmentedRecordDefinition("S", List.of(TYPE, SEGMENT_INDICATOR), List.of(Segment1.definition()));
    }

  }

  static final class H {

    static final StringFieldDefinition TYPE;
    static final UnsignedFieldDefinition DATE_FIELD1;
    static final UnsignedFieldDefinition TIME_FIELD1;
    static final UnsignedFieldDefinition DATE_FIELD2;
    static final UnsignedFieldDefinition TIME_FIELD2;
    static final UnsignedFieldDefinition DATE_FIELD3;
    static final UnsignedFieldDefinition TIME_FIELD3;
    static final UnsignedFieldDefinition BIG_INTEGER_FIELD;
    static final UnsignedFieldDefinition BIG_INTEGER_FIELD_EXPONENT;

    static {
      FieldBuilder builder = new FieldBuilder();
      TYPE = builder.buildTrimmedStringField("TYPE", 1);
      DATE_FIELD1 = builder.buildUnsignedField("DATE-FIELD1", 8);
      TIME_FIELD1 = builder.buildUnsignedField("TIME-FIELD1", 6);
      DATE_FIELD2 = builder.buildUnsignedField("DATE-FIELD2", 8);
      TIME_FIELD2 = builder.buildUnsignedField("TIME-FIELD2", 6);
      DATE_FIELD3 = builder.buildUnsignedField("DATE-FIELD3", 8);
      TIME_FIELD3 = builder.buildUnsignedField("TIME-FIELD3", 8);
      BIG_INTEGER_FIELD = builder.buildUnsignedField("FIELD-6", 6);
      BIG_INTEGER_FIELD_EXPONENT = builder.buildUnsignedField("FIELD-7", 1);
    }

    static FixedLengthRecordDefinition definition() {
      return new FixedLengthRecordDefinition("H", List.of(TYPE, DATE_FIELD1, TIME_FIELD1, DATE_FIELD2, TIME_FIELD2, DATE_FIELD3, TIME_FIELD3, BIG_INTEGER_FIELD, BIG_INTEGER_FIELD_EXPONENT));
    }

  }

  static final class H2 {

    static final StringFieldDefinition TYPE;
    static final UnsignedFieldDefinition BIG_INTEGER_FIELD;
    static final UnsignedFieldDefinition BIG_INTEGER_FIELD_EXPONENT;

    static {
      FieldBuilder builder = new FieldBuilder();
      TYPE = builder.buildTrimmedStringField("TYPE", 1);
      BIG_INTEGER_FIELD = builder.buildUnsignedField("FIELD-6", 6);
      BIG_INTEGER_FIELD_EXPONENT = builder.buildUnsignedField("FIELD-7", 1);
    }

    static FixedLengthRecordDefinition definition() {
      return new FixedLengthRecordDefinition("H", List.of(TYPE, BIG_INTEGER_FIELD, BIG_INTEGER_FIELD_EXPONENT));
    }

  }
  


  static final class H3 {

    static final StringFieldDefinition TYPE;
    static final StringFieldDefinition SEGMENT_INDICATOR;

    static {
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      SEGMENT_INDICATOR = new TrimmedStringFieldDefinition("SI1", 1, TYPE.getOffset() + TYPE.getLength());
    }

    static class Segment1 {
      
      static final SegmentFieldDefinition<UnsignedFieldDefinition> DATE_FIELD1;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> TIME_FIELD1;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> DATE_FIELD2;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> TIME_FIELD2;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> DATE_FIELD3;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> TIME_FIELD3;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> BIG_INTEGER_FIELD;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> BIG_INTEGER_FIELD_EXPONENT;

      static {
        SegmentedFieldBuilder builder = new SegmentedFieldBuilder();
        DATE_FIELD1 = builder.buildUnsignedField("DATE-FIELD1", 8);
        TIME_FIELD1 = builder.buildUnsignedField("TIME-FIELD1", 6);
        DATE_FIELD2 = builder.buildUnsignedField("DATE-FIELD2", 8);
        TIME_FIELD2 = builder.buildUnsignedField("TIME-FIELD2", 6);
        DATE_FIELD3 = builder.buildUnsignedField("DATE-FIELD3", 8);
        TIME_FIELD3 = builder.buildUnsignedField("TIME-FIELD3", 8);
        BIG_INTEGER_FIELD = builder.buildUnsignedField("FIELD-6", 6);
        BIG_INTEGER_FIELD_EXPONENT = builder.buildUnsignedField("FIELD-7", 1);
      }

      static RecordDefinition.SegmentDefinition definition() {
        return new RecordDefinition.SegmentDefinition(0, S.SEGMENT_INDICATOR, List.of(DATE_FIELD1, TIME_FIELD1, DATE_FIELD2, TIME_FIELD2, DATE_FIELD3, TIME_FIELD3, BIG_INTEGER_FIELD, BIG_INTEGER_FIELD_EXPONENT));
      }
    }

    static SegmentedRecordDefinition definition() {
      return new SegmentedRecordDefinition("H", List.of(TYPE, SEGMENT_INDICATOR), List.of(Segment1.definition()));
    }

  }

  private MapWritableLineCreator lineCreator;

  @BeforeEach
  void setUp() {
    this.lineCreator = new MapWritableLineCreator();
  }

  private Map<FieldDefinition, Object> writeLine(FixedLengthRecordDefinition recordDefinition, Consumer<WritableLine> lineConsumer) {
    MapWritableLine line = (MapWritableLine) this.lineCreator.writableLineFor(recordDefinition);

    lineConsumer.accept(line);

    return line.getValues();
  }
  
  private Map<FieldDefinition, Object> writeLine(SegmentedRecordDefinition recordDefinition, List<SegmentIndicator> segmentIndicators,
      Consumer<WritableLine> lineConsumer) {
    MapWritableLine line = (MapWritableLine) this.lineCreator.writableLineFor(recordDefinition, segmentIndicators);
    
    lineConsumer.accept(line);
    
    return line.getValues();
  }

  @Test
  void writeContent() {
    Map<FieldDefinition, Object> actual = writeLine(R.definition(), line -> {
      line.writeString(R.FIELD1, "Fi\u00E9ld1");
      line.writeString(R.FIELD2, "Fi\u00E9ld");
      line.writeString(R.FIELD3, null);
      line.writeUnsignedInt(R.FIELD6, 12);
      line.writeUnsignedInt(R.FIELD7, 3);
    });
    assertEquals(Map.ofEntries(
        entry(R.TYPE, "R"),
        entry(R.FIELD1, "Fi\u00E9ld1"),
        entry(R.FIELD2, "Fi\u00E9ld"),
        entry(R.FIELD3, ""),
        entry(R.FIELD6, 12),
        entry(R.FIELD7, 3)
        ), actual);
  }

  @Test
  void writeEmpty() {
    Map<FieldDefinition, Object> content = writeLine(R.definition(), _ -> {
      // empty
    });
    assertEquals(Map.ofEntries(
        entry(R.TYPE, "R")
        ), content);
  }

  @Test
  void writeInvalid() {
    writeLine(R.definition(), line -> {
      assertThrows(IllegalArgumentException.class, () -> line.writeString(R.FIELD1, "Field12"));
      assertThrows(IllegalArgumentException.class, () -> line.writeUnsignedInt(R.FIELD6, -1));
      assertThrows(IllegalArgumentException.class, () -> line.writeUnsignedInt(R.FIELD6, 100));
    });
  }

  @Test
  void writeHighLevel() {
    Map<FieldDefinition, Object> content = writeLine(H.definition(), line -> {
      line.writeLocalDate(H.DATE_FIELD1, LocalDate.of(2001, 4, 5));
      line.writeLocalTime(H.TIME_FIELD1, LocalTime.of(10, 15, 23));
      LocalDateTime expectedLocalDateTime2 = LocalDateTime.of(LocalDate.of(2008, 1, 15), LocalTime.of(16, 53, 8));
      line.writeLocalDateTime(H.DATE_FIELD2, H.TIME_FIELD2, expectedLocalDateTime2);
      LocalDateTime expectedLocalDateTime3 = LocalDateTime.of(LocalDate.of(2015, 4, 14), LocalTime.of(12, 28, 42, 123456789));
      line.writeLocalDateTime(H.DATE_FIELD3, H.TIME_FIELD3, expectedLocalDateTime3);
      line.writeBigDecimal(H.BIG_INTEGER_FIELD, H.BIG_INTEGER_FIELD_EXPONENT, BigDecimal.valueOf(12345L, 2), 2);
    });
    Map<FieldDefinition, Object> expected = Map.ofEntries(
        entry(H.TYPE, H.definition().getType()),
        entry(H.DATE_FIELD1, 20010405),
        entry(H.TIME_FIELD1, 101523),
        entry(H.DATE_FIELD2, 20080115),
        entry(H.TIME_FIELD2, 165308),
        entry(H.DATE_FIELD3, 20150414),
        entry(H.TIME_FIELD3, 12284212),
        entry(H.BIG_INTEGER_FIELD, 12345),
        entry(H.BIG_INTEGER_FIELD_EXPONENT, 2));
    assertEquals(expected, content);
  }

  @Test
  void writeHighLevelNull() {
    Map<FieldDefinition, Object> content = writeLine(H.definition(), line -> {
      line.writeLocalDate(H.DATE_FIELD1, null);
      line.writeLocalTime(H.TIME_FIELD1, null);
      line.writeLocalDateTime(H.DATE_FIELD2, H.TIME_FIELD2, null);
      line.writeLocalDateTime(H.DATE_FIELD3, H.TIME_FIELD3, null);
      line.writeBigDecimal(H.BIG_INTEGER_FIELD, H.BIG_INTEGER_FIELD_EXPONENT, null, 2);
    });
    Map<FieldDefinition, Object> expected = Map.ofEntries(
        entry(H.TYPE, H.definition().getType()),
        entry(H.DATE_FIELD1, 0),
        entry(H.TIME_FIELD1, 0),
        entry(H.DATE_FIELD2, 0),
        entry(H.TIME_FIELD2, 0),
        entry(H.DATE_FIELD3, 0),
        entry(H.TIME_FIELD3, 0),
        entry(H.BIG_INTEGER_FIELD, 0),
        entry(H.BIG_INTEGER_FIELD_EXPONENT, 2));
    assertEquals(expected, content);
  }

  @Test
  void writeBigDecimal() {
    Map<FieldDefinition, Object> actual = writeLine(H2.definition(), line -> {
      line.writeBigDecimal(H2.BIG_INTEGER_FIELD, H2.BIG_INTEGER_FIELD_EXPONENT, BigDecimal.valueOf(1234L, 2), 2);
    });
    Map<FieldDefinition, Object> expected = Map.ofEntries(
        entry(H2.TYPE, H2.definition().getType()),
        entry(H2.BIG_INTEGER_FIELD, 1234),
        entry(H2.BIG_INTEGER_FIELD_EXPONENT, 2));
    assertEquals(expected, actual);
  }

  @Test
  void segmentIndicatorAbsent() {
    Map<FieldDefinition, Object> actual = writeLine(S.definition(), List.of(SegmentIndicator.ABSENT), line -> {
      assertThrows(IllegalStateException.class, () -> line.writeString(S.Segment1.FIELD1, "hello"));
    });
    assertEquals(Map.ofEntries(
        entry(S.TYPE, "S"),
        entry(S.SEGMENT_INDICATOR, Character.toString(SegmentIndicator.ABSENT_VALUE))
        ), actual);
  }

  @Test
  void segmentIndicatorSpaces() {
    Map<FieldDefinition, Object> actual = writeLine(S.definition(), List.of(SegmentIndicator.SPACES), line -> {
      assertThrows(IllegalStateException.class, () -> line.writeString(S.Segment1.FIELD1, "hello"));
    });
    assertEquals(Map.ofEntries(
        entry(S.TYPE, "S"),
        entry(S.SEGMENT_INDICATOR, Character.toString(SegmentIndicator.SPACES_VALUE))
        ), actual);
  }

  @Test
  void writeSegmentedContent() {
    Map<FieldDefinition, Object> actual = writeLine(S.definition(), List.of(SegmentIndicator.PRESENT), line -> {
      line.writeString(S.Segment1.FIELD1, "Fi\u00E9ld1");
      line.writeString(S.Segment1.FIELD2, "Fi\u00E9ld");
      line.writeString(S.Segment1.FIELD3, null);
      line.writeUnsignedInt(S.Segment1.FIELD6, 12);
      line.writeUnsignedInt(S.Segment1.FIELD7, 3);
    });
    assertEquals(Map.ofEntries(
        entry(S.TYPE, "S"),
        entry(S.SEGMENT_INDICATOR, Character.toString(SegmentIndicator.PRESENT_VALUE)),
        entry(S.Segment1.FIELD1, "Fi\u00E9ld1"),
        entry(S.Segment1.FIELD2, "Fi\u00E9ld"),
        entry(S.Segment1.FIELD3, ""),
        entry(S.Segment1.FIELD6, 12),
        entry(S.Segment1.FIELD7, 3)
        ), actual);
  }

  @Test
  void writeSegmentedContentHighLevel() {
    Map<FieldDefinition, Object> actual = writeLine(H3.definition(), List.of(SegmentIndicator.PRESENT), line -> {
      line.writeLocalDate(H3.Segment1.DATE_FIELD1, LocalDate.of(2001, 4, 5));
      line.writeLocalTime(H3.Segment1.TIME_FIELD1, LocalTime.of(10, 15, 23));
      LocalDateTime expectedLocalDateTime2 = LocalDateTime.of(LocalDate.of(2008, 1, 15), LocalTime.of(16, 53, 8));
      line.writeLocalDateTime(H3.Segment1.DATE_FIELD2, H3.Segment1.TIME_FIELD2, expectedLocalDateTime2);
      LocalDateTime expectedLocalDateTime3 = LocalDateTime.of(LocalDate.of(2015, 4, 14), LocalTime.of(12, 28, 42, 123456789));
      line.writeLocalDateTime(H3.Segment1.DATE_FIELD3, H3.Segment1.TIME_FIELD3, expectedLocalDateTime3);
      line.writeBigDecimal(H3.Segment1.BIG_INTEGER_FIELD, H3.Segment1.BIG_INTEGER_FIELD_EXPONENT, BigDecimal.valueOf(12345L, 2), 2);
    });
    assertEquals(Map.ofEntries(
        entry(H3.TYPE, "H"),
        entry(H3.SEGMENT_INDICATOR, Character.toString(SegmentIndicator.PRESENT_VALUE)),
        entry(H3.Segment1.DATE_FIELD1, 20010405),
        entry(H3.Segment1.TIME_FIELD1, 101523),
        entry(H3.Segment1.DATE_FIELD2, 20080115),
        entry(H3.Segment1.TIME_FIELD2, 165308),
        entry(H3.Segment1.DATE_FIELD3, 20150414),
        entry(H3.Segment1.TIME_FIELD3, 12284212),
        entry(H3.Segment1.BIG_INTEGER_FIELD, 12345),
        entry(H3.Segment1.BIG_INTEGER_FIELD_EXPONENT, 2)
        ), actual);
  }

  @Test
  void writeSegmentedContentHighLevelToNull() {
    Map<FieldDefinition, Object> actual = writeLine(H3.definition(), List.of(SegmentIndicator.PRESENT), line -> {
      line.writeLocalDate(H3.Segment1.DATE_FIELD1, null);
      line.writeLocalTime(H3.Segment1.TIME_FIELD1, null);
      line.writeLocalDateTime(H3.Segment1.DATE_FIELD2, H3.Segment1.TIME_FIELD2, null);
      line.writeLocalDateTime(H3.Segment1.DATE_FIELD3, H3.Segment1.TIME_FIELD3, null);
      line.writeBigDecimal(H3.Segment1.BIG_INTEGER_FIELD, H3.Segment1.BIG_INTEGER_FIELD_EXPONENT, null, 2);
    });
    assertEquals(Map.ofEntries(
        entry(H3.TYPE, "H"),
        entry(H3.SEGMENT_INDICATOR, Character.toString(SegmentIndicator.PRESENT_VALUE)),
        entry(H3.Segment1.DATE_FIELD1, 0),
        entry(H3.Segment1.TIME_FIELD1, 0),
        entry(H3.Segment1.DATE_FIELD2, 0),
        entry(H3.Segment1.TIME_FIELD2, 0),
        entry(H3.Segment1.DATE_FIELD3, 0),
        entry(H3.Segment1.TIME_FIELD3, 0),
        entry(H3.Segment1.BIG_INTEGER_FIELD, 0),
        entry(H3.Segment1.BIG_INTEGER_FIELD_EXPONENT, 2)
        ), actual);
  }

}
