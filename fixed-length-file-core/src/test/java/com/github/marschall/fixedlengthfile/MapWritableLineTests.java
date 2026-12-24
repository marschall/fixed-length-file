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
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      FIELD1 = new TrimmedStringFieldDefinition("FIELD-1", 6, TYPE.getOffset() + TYPE.getLength());
      FIELD2 = new TrimmedStringFieldDefinition("FIELD-2", 6, FIELD1.getOffset() + FIELD1.getLength());
      FIELD3 = new TrimmedStringFieldDefinition("FIELD-3", 6, FIELD2.getOffset() + FIELD2.getLength());
      FIELD6 = new UnsignedFieldDefinition("FIELD-6", 2, FIELD3.getOffset() + FIELD3.getLength());
      FIELD7 = new UnsignedFieldDefinition("FIELD-7", 2, FIELD6.getOffset() + FIELD6.getLength());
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
      SEGMENT_INDICATOR = new TrimmedStringFieldDefinition("FIELD-1", 1, TYPE.getOffset() + TYPE.getLength());
    }

    static class Segment1 {

      static final SegmentFieldDefinition<StringFieldDefinition> FIELD1;
      static final SegmentFieldDefinition<StringFieldDefinition> FIELD2;
      static final SegmentFieldDefinition<StringFieldDefinition> FIELD3;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> FIELD6;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> FIELD7;

      static {
        FIELD1 = new SegmentFieldDefinition<>(0, new TrimmedStringFieldDefinition("FIELD-1", 6, 0));
        FIELD2 = new SegmentFieldDefinition<>(0, new TrimmedStringFieldDefinition("FIELD-2", 6,
            FIELD1.getDelegate().getOffset() + FIELD1.getDelegate().getLength()));
        FIELD3 = new SegmentFieldDefinition<>(0, new TrimmedStringFieldDefinition("FIELD-3", 6,
            FIELD2.getDelegate().getOffset() + FIELD2.getDelegate().getLength()));
        FIELD6 = new SegmentFieldDefinition<>(0, new UnsignedFieldDefinition("FIELD-6", 2,
            FIELD3.getDelegate().getOffset() + FIELD3.getDelegate().getLength()));
        FIELD7 = new SegmentFieldDefinition<>(0, new UnsignedFieldDefinition("FIELD-7", 2,
            FIELD6.getDelegate().getOffset() + FIELD6.getDelegate().getLength()));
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
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      DATE_FIELD1 = new UnsignedFieldDefinition("DATE-FIELD1", 8, TYPE.getOffset() + TYPE.getLength());
      TIME_FIELD1 = new UnsignedFieldDefinition("TIME-FIELD1", 6, DATE_FIELD1.getOffset() + DATE_FIELD1.getLength());
      DATE_FIELD2 = new UnsignedFieldDefinition("DATE-FIELD2", 8, TIME_FIELD1.getOffset() + TIME_FIELD1.getLength());
      TIME_FIELD2 = new UnsignedFieldDefinition("TIME-FIELD2", 6, DATE_FIELD2.getOffset() + DATE_FIELD2.getLength());
      DATE_FIELD3 = new UnsignedFieldDefinition("DATE-FIELD3", 8, TIME_FIELD2.getOffset() + TIME_FIELD2.getLength());
      TIME_FIELD3 = new UnsignedFieldDefinition("TIME-FIELD3", 8, DATE_FIELD3.getOffset() + DATE_FIELD3.getLength());
      BIG_INTEGER_FIELD = new UnsignedFieldDefinition("FIELD-6", 6, TIME_FIELD3.getOffset() + TIME_FIELD3.getLength());
      BIG_INTEGER_FIELD_EXPONENT = new UnsignedFieldDefinition("FIELD-7", 1, BIG_INTEGER_FIELD.getOffset() + BIG_INTEGER_FIELD.getLength());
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
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      BIG_INTEGER_FIELD = new UnsignedFieldDefinition("FIELD-6", 6, TYPE.getOffset() + TYPE.getLength());
      BIG_INTEGER_FIELD_EXPONENT = new UnsignedFieldDefinition("FIELD-7", 1, BIG_INTEGER_FIELD.getOffset() + BIG_INTEGER_FIELD.getLength());
    }

    static FixedLengthRecordDefinition definition() {
      return new FixedLengthRecordDefinition("H", List.of(TYPE, BIG_INTEGER_FIELD, BIG_INTEGER_FIELD_EXPONENT));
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

}
