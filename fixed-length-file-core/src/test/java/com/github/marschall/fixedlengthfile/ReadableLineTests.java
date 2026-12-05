package com.github.marschall.fixedlengthfile;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.openjdk.jol.info.ClassLayout;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition.TrimmedStringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition.VerbatimStringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;
import com.github.marschall.fixedlengthfile.FileDefinition.Version;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

class ReadableLineTests {

  private static final FileDefinition FILE_DEFINITION1 = new FileDefinition(Version.of(1, 0), List.of(R1.definition()));
  private static final FileDefinition FILE_DEFINITION2 = new FileDefinition(Version.of(1, 0), List.of(R2.definition()));

  private static final String LINE1 = "RFi\u00E9ld1Fi\u00E9ld  i\u00E9ld3  \u00E9l        12 ";
  private static final String LINE2 = "RFi\u00E9ld2Fi\u00E9l    \u00E9ld4  \u00E9ld       34 ";
  private static final String LINE3 = "RY20260809205213205214561234567890122x";

  static final class R1 {

    static final StringFieldDefinition TYPE;
    static final StringFieldDefinition FIELD1;
    static final StringFieldDefinition FIELD2;
    static final StringFieldDefinition FIELD3;
    static final StringFieldDefinition FIELD4;
    static final StringFieldDefinition FIELD5;
    static final UnsignedFieldDefinition FIELD6;
    static final StringFieldDefinition FIELD8;

    static {
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      FIELD1 = new TrimmedStringFieldDefinition("FIELD-1", 6, TYPE.getOffset() + TYPE.getLength());
      FIELD2 = new TrimmedStringFieldDefinition("FIELD-2", 6, FIELD1.getOffset() + FIELD1.getLength());
      FIELD3 = new TrimmedStringFieldDefinition("FIELD-3", 6, FIELD2.getOffset() + FIELD1.getLength());
      FIELD4 = new TrimmedStringFieldDefinition("FIELD-4", 6, FIELD3.getOffset() + FIELD3.getLength());
      FIELD5 = new TrimmedStringFieldDefinition("FIELD-5", 6, FIELD4.getOffset() + FIELD4.getLength());
      FIELD6 = new UnsignedFieldDefinition("FIELD-6", 2, FIELD5.getOffset() + FIELD5.getLength());
      FIELD8 = new VerbatimStringFieldDefinition("FIELD-8", 1, FIELD6.getOffset() + FIELD6.getLength());
    }

    static RecordDefinition definition() {
      return new FixedLengthRecordDefinition("R", List.of(TYPE, FIELD1, FIELD2, FIELD3, FIELD4, FIELD5, FIELD6, FIELD8));
    }

  }

  static final class R2 {

    static final StringFieldDefinition TYPE;
    static final UnsignedFieldDefinition DATE_FIELD;
    static final UnsignedFieldDefinition TIME_FIELD6;
    static final UnsignedFieldDefinition TIME_FIELD8;
    static final UnsignedFieldDefinition AMOUNT_FIELD;
    static final UnsignedFieldDefinition EXPONENT_FIELD;
    
    static {
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      DATE_FIELD = new UnsignedFieldDefinition("DATE-FIELD", 8, TYPE.getOffset() + TYPE.getLength());
      TIME_FIELD6 = new UnsignedFieldDefinition("TIME-FIELD-6", 6, DATE_FIELD.getOffset() + DATE_FIELD.getLength());
      TIME_FIELD8 = new UnsignedFieldDefinition("TIME-FIELD-8", 8, TIME_FIELD6.getOffset() + TIME_FIELD6.getLength());
      AMOUNT_FIELD = new UnsignedFieldDefinition("AMOUNT-FIELD", 12, TIME_FIELD8.getOffset() + TIME_FIELD8.getLength());
      EXPONENT_FIELD = new UnsignedFieldDefinition("EXPONENT-FIELD", 1, AMOUNT_FIELD.getOffset() + AMOUNT_FIELD.getLength());
    }

    static RecordDefinition definition() {
      return new FixedLengthRecordDefinition("R", List.of(TYPE, DATE_FIELD, TIME_FIELD6, TIME_FIELD8, AMOUNT_FIELD, EXPONENT_FIELD));
    }

  }

  static final class R3 {

    static final StringFieldDefinition TYPE;
    static final StringFieldDefinition SEGMENT_INDICATOR;

    static {
      TYPE = new TrimmedStringFieldDefinition("TYPE", 1, 0);
      SEGMENT_INDICATOR = new TrimmedStringFieldDefinition("SEG-IND1", 1, TYPE.getOffset() + TYPE.getLength());
    }

    static RecordDefinition definition() {
      return new SegmentedRecordDefinition("R", List.of(TYPE, SEGMENT_INDICATOR), List.of(Segment1.definition()));
    }

    static final class Segment1 {

      static final SegmentFieldDefinition<UnsignedFieldDefinition> DATE_FIELD;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> TIME_FIELD6;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> TIME_FIELD8;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> AMOUNT_FIELD;
      static final SegmentFieldDefinition<UnsignedFieldDefinition> EXPONENT_FIELD;
      static final SegmentFieldDefinition<StringFieldDefinition> STRING_FIELD;

      static {

        DATE_FIELD = new SegmentFieldDefinition<>(0, new UnsignedFieldDefinition("DATE-FIELD", 8, 0));
        TIME_FIELD6 = new SegmentFieldDefinition<>(0, new UnsignedFieldDefinition("TIME-FIELD-6", 6,
            DATE_FIELD.getDelegate().getOffset() + DATE_FIELD.getDelegate().getLength()));
        TIME_FIELD8 = new SegmentFieldDefinition<>(0, new UnsignedFieldDefinition("TIME-FIELD-8", 8,
            TIME_FIELD6.getDelegate().getOffset() + TIME_FIELD6.getDelegate().getLength()));
        AMOUNT_FIELD = new SegmentFieldDefinition<>(0, new UnsignedFieldDefinition("AMOUNT-FIELD", 12,
            TIME_FIELD8.getDelegate().getOffset() + TIME_FIELD8.getDelegate().getLength()));
        EXPONENT_FIELD = new SegmentFieldDefinition<>(0, new UnsignedFieldDefinition("EXPONENT-FIELD", 1,
            AMOUNT_FIELD.getDelegate().getOffset() + AMOUNT_FIELD.getDelegate().getLength()));
        STRING_FIELD = new SegmentFieldDefinition<>(0, new VerbatimStringFieldDefinition("STRING-FIELD", 1,
            EXPONENT_FIELD.getDelegate().getOffset() + EXPONENT_FIELD.getDelegate().getLength()));
      }

      static RecordDefinition.SegmentDefinition definition() {
        return new RecordDefinition.SegmentDefinition(0, R3.SEGMENT_INDICATOR, List.of(DATE_FIELD, TIME_FIELD6, TIME_FIELD8, AMOUNT_FIELD, EXPONENT_FIELD, STRING_FIELD));
      }

    }

  }

  @Test
  void recordDefinitionLength() {
    var fileDefinition = FILE_DEFINITION1;
    var recordDefinition = fileDefinition.getRecordDefinition("R");
    assertNotNull(recordDefinition);
    assertEquals(34, recordDefinition.getMaximumLength(), "maximum record length");
  }

  @Test
  void readLines() throws IOException {

    var path = Path.of("src/test/resources/sample.txt");

    var parser = new FileDefinitionFixedLengthFileParser(FILE_DEFINITION1);
    parser.parseFile(path, file -> {
      file.parseLines((recordType, recordNumber, line) -> {
        assertEquals("R", recordType, "record type");
        if (recordNumber == 0) {
          assertEquals("Fi\u00E9ld1", line.readTrimmedString(R1.FIELD1));
          assertEquals("Fi\u00E9ld", line.readTrimmedString(R1.FIELD2));
          assertEquals("i\u00E9ld3", line.readTrimmedString(R1.FIELD3));
          assertEquals("\u00E9l", line.readTrimmedString(R1.FIELD4));
          assertSame("", line.readTrimmedString(R1.FIELD5));
          assertEquals(12, line.readUnsignedInt(R1.FIELD6));
          assertEquals(" ", line.readTrimmedString(R1.FIELD8));

        } else if (recordNumber == 1) {
          assertEquals("Fi\u00E9ld2", line.readTrimmedString(R1.FIELD1));
          assertEquals("Fi\u00E9l", line.readTrimmedString(R1.FIELD2));
          assertEquals("\u00E9ld4", line.readTrimmedString(R1.FIELD3));
          assertEquals("\u00E9ld", line.readTrimmedString(R1.FIELD4));
          assertSame("", line.readTrimmedString(R1.FIELD5));
          assertEquals(34, line.readUnsignedInt(R1.FIELD6));
          assertEquals(" ", line.readTrimmedString(R1.FIELD8));

        } else {
          fail(() -> "unexpected record number: " + recordNumber);
        }
      });
    });

  }

  @Test
  void asReader_readAllAsString() throws IOException {
    var path = Path.of("src/test/resources/sample.txt");

    var parser = new FileDefinitionFixedLengthFileParser(FILE_DEFINITION1);
    parser.parseFile(path, file -> {
      file.parseLines((recordType, recordNumber, line) -> {
        assertEquals("R", recordType, "record type");
        if (recordNumber == 0) {
          String content;
          try {
            content = line.asReader().readAllAsString();
          } catch (IOException e) {
            fail(e);
            return;
          }
          assertEquals(LINE1, content);

        } else if (recordNumber == 1) {
          String content;
          try {
            content = line.asReader().readAllAsString();
          } catch (IOException e) {
            fail(e);
            return;
          }
          assertEquals(LINE2, content);
        } else {
          fail(() -> "unexpected record number: " + recordNumber);
        }
      });
    });
  }

  @Test
  void asReader_read() throws IOException {
    var path = Path.of("src/test/resources/sample.txt");
    
    var parser = new FileDefinitionFixedLengthFileParser(FILE_DEFINITION1);
    parser.parseFile(path, file -> {
      file.parseLines((recordType, recordNumber, line) -> {
        assertEquals("R", recordType, "record type");
        if (recordNumber == 0) {
          int read;
          char[] content = new char[128];
          try {
            Reader reader = line.asReader();
            read = reader.read(content, 1, LINE1.length());
          } catch (IOException e) {
            fail(e);
            return;
          }
          assertEquals(read, LINE1.length(), "line length");
          char[] expected = new char[content.length];
          LINE1.getChars(0, LINE1.length(), expected, 1);
          assertArrayEquals(expected, content);
          
        } else if (recordNumber == 1) {
          int read;
          char[] content = new char[128];
          try {
            Reader reader = line.asReader();
            read = reader.read(content, 1, LINE2.length());
          } catch (IOException e) {
            fail(e);
            return;
          }
          assertEquals(read, LINE2.length());
          char[] expected = new char[content.length];
          LINE2.getChars(0, LINE2.length(), expected, 1);
          assertArrayEquals(expected, content);
        } else {
          fail(() -> "unexpected record number: " + recordNumber);
        }
      });
    });
  }

  @Test
  void bufferedReadableLine1() throws IOException {
    var fileDefinition = FILE_DEFINITION1;
    var line = new BufferedReadableLine(fileDefinition);
    line.initializeFrom(new StringReader(LINE1));

    assertEquals("Fi\u00E9ld1", line.readTrimmedString(R1.FIELD1));
    assertEquals("Fi\u00E9ld", line.readTrimmedString(R1.FIELD2));
    assertEquals("i\u00E9ld3", line.readTrimmedString(R1.FIELD3));
    assertEquals("\u00E9l", line.readTrimmedString(R1.FIELD4));
    assertSame("", line.readTrimmedString(R1.FIELD5));
    assertEquals(12, line.readUnsignedInt(R1.FIELD6));
    assertEquals(" ", line.readTrimmedString(R1.FIELD8));
  }

  @Test
  void bufferedReadableLine2() throws IOException {
    var fileDefinition = FILE_DEFINITION1;
    var line = new BufferedReadableLine(fileDefinition);
    line.initializeFrom(new StringReader(LINE2));

    assertEquals("Fi\u00E9ld2", line.readTrimmedString(R1.FIELD1));
    assertEquals("Fi\u00E9l", line.readTrimmedString(R1.FIELD2));
    assertEquals("\u00E9ld4", line.readTrimmedString(R1.FIELD3));
    assertEquals("\u00E9ld", line.readTrimmedString(R1.FIELD4));
    assertSame("", line.readTrimmedString(R1.FIELD5));
    assertEquals(34, line.readUnsignedInt(R1.FIELD6));
    assertEquals(" ", line.readTrimmedString(R1.FIELD8));
  }

  @Test
  void readHighLevelTypesFromSegments() throws IOException {
    var fileDefinition = new FileDefinition(Version.of(1, 0), List.of(R3.definition()));
    var line = new BufferedReadableLine(fileDefinition);
    line.initializeFrom(new StringReader(LINE3));

    assertEquals("R", line.readTrimmedString(R3.TYPE));
    assertSame(SegmentIndicator.PRESENT, line.readSegmentIndicator(R3.SEGMENT_INDICATOR));

    assertEquals(LocalDate.of(2026, 8, 9), line.readLocalDate(R3.Segment1.DATE_FIELD));
    assertEquals(LocalTime.of(20, 52, 13), line.readLocalTime(R3.Segment1.TIME_FIELD6));
    assertEquals(LocalTime.of(20, 52, 14, 560_000_000), line.readLocalTime(R3.Segment1.TIME_FIELD8));

    LocalDateTime expectedLocalDateTime6 = LocalDateTime.of(LocalDate.of(2026, 8, 9), LocalTime.of(20, 52, 13));
    assertEquals(expectedLocalDateTime6, line.readLocalDateTime(R3.Segment1.DATE_FIELD, R3.Segment1.TIME_FIELD6));
    LocalDateTime expectedLocalDateTime8 = LocalDateTime.of(LocalDate.of(2026, 8, 9), LocalTime.of(20, 52, 14, 560_000_000));
    assertEquals(expectedLocalDateTime8, line.readLocalDateTime(R3.Segment1.DATE_FIELD, R3.Segment1.TIME_FIELD8));

    assertThat(line.readBigDecimal(R3.Segment1.AMOUNT_FIELD, R3.Segment1.EXPONENT_FIELD)).isEqualByComparingTo(new BigDecimal("1234567890.12"));
    assertEquals("x", line.readTrimmedString(R3.Segment1.STRING_FIELD));
  }

  @Test
  void readHighLevelTypes() throws IOException {

    var path = Path.of("src/test/resources/sample_high_level_types");

    var parser = new FileDefinitionFixedLengthFileParser(FILE_DEFINITION2);
    parser.parseFile(path, file -> {
      file.parseLines((recordType, recordNumber, line) -> {
        assertEquals("R", recordType, "record type");
        assertEquals(0, recordNumber, "record number");

        assertEquals(LocalDate.of(2026, 8, 9), line.readLocalDate(R2.DATE_FIELD));
        assertEquals(LocalTime.of(20, 52, 13), line.readLocalTime(R2.TIME_FIELD6));
        assertEquals(LocalTime.of(20, 52, 14, 560_000_000), line.readLocalTime(R2.TIME_FIELD8));

        LocalDateTime expectedLocalDateTime6 = LocalDateTime.of(LocalDate.of(2026, 8, 9), LocalTime.of(20, 52, 13));
        assertEquals(expectedLocalDateTime6, line.readLocalDateTime(R2.DATE_FIELD, R2.TIME_FIELD6));
        LocalDateTime expectedLocalDateTime8 = LocalDateTime.of(LocalDate.of(2026, 8, 9), LocalTime.of(20, 52, 14, 560_000_000));
        assertEquals(expectedLocalDateTime8, line.readLocalDateTime(R2.DATE_FIELD, R2.TIME_FIELD8));

        assertThat(line.readBigDecimal(R2.AMOUNT_FIELD, R2.EXPONENT_FIELD)).isEqualByComparingTo(new BigDecimal("1234567890.12"));
      });
    });
  }
  
  private String mapReadableLineToString(MapReadableLine line) throws IOException {
    try (var reader = line.asReader()) {
      return reader.readAllAsString();
    }
  }

  @Test
  void mapWithoutValues() throws IOException {
    Map<FieldDefinition, Object> values = Map.ofEntries(entry(R1.TYPE, "R"));
    MapReadableLine line = new MapReadableLine(R1.definition(), values);
    assertEquals(LINE1.length(), line.getLength());
    
    assertEquals("R                              00 ", mapReadableLineToString(line));
  }

  @Test
  void mapWithoutSegments() throws IOException {
    Map<FieldDefinition, Object> values = Map.ofEntries(
        entry(R1.TYPE, "R"),
        entry(R1.FIELD1, "Fi\u00E9ld1"),
        entry(R1.FIELD2, "Fi\u00E9ld"),
        entry(R1.FIELD3, " i\u00E9ld3"),
        entry(R1.FIELD4, "  \u00E9l"),
        entry(R1.FIELD5, ""),
        entry(R1.FIELD6, 12),
        entry(R1.FIELD8, " "));
    MapReadableLine line = new MapReadableLine(R1.definition(), values);
    assertEquals(LINE1.length(), line.getLength());

    assertEquals("R", line.readTrimmedString(R1.TYPE));
    assertEquals("Fi\u00E9ld1", line.readTrimmedString(R1.FIELD1));
    assertEquals("Fi\u00E9ld", line.readTrimmedString(R1.FIELD2));
    assertEquals(" i\u00E9ld3", line.readTrimmedString(R1.FIELD3));
    assertEquals("  \u00E9l", line.readTrimmedString(R1.FIELD4));
    assertSame("", line.readTrimmedString(R1.FIELD5));
    assertEquals(12, line.readUnsignedInt(R1.FIELD6));
    assertEquals(" ", line.readTrimmedString(R1.FIELD8));

      assertEquals(LINE1, mapReadableLineToString(line));
  }

  @Test
  void mapWithSegments() throws IOException {
    Map<FieldDefinition, Object> values = Map.ofEntries(
        entry(R3.TYPE, "R"),
        entry(R3.SEGMENT_INDICATOR, Character.toString(SegmentIndicator.PRESENT_VALUE)),
        entry(R3.Segment1.DATE_FIELD, 20260809),
        entry(R3.Segment1.TIME_FIELD6, 205213),
        entry(R3.Segment1.TIME_FIELD8, 20521456),
        entry(R3.Segment1.AMOUNT_FIELD, 123456789012L),
        entry(R3.Segment1.EXPONENT_FIELD, 2),
        entry(R3.Segment1.STRING_FIELD, "x"));
    MapReadableLine line = new MapReadableLine(R3.definition(), values);
    assertEquals(LINE3.length(), line.getLength());

    assertEquals("R", line.readTrimmedString(R3.TYPE));
    assertSame(SegmentIndicator.PRESENT, line.readSegmentIndicator(R3.SEGMENT_INDICATOR));

    assertEquals(LocalDate.of(2026, 8, 9), line.readLocalDate(R3.Segment1.DATE_FIELD));
    assertEquals(LocalTime.of(20, 52, 13), line.readLocalTime(R3.Segment1.TIME_FIELD6));
    assertEquals(LocalTime.of(20, 52, 14, 560_000_000), line.readLocalTime(R3.Segment1.TIME_FIELD8));

    LocalDateTime expectedLocalDateTime6 = LocalDateTime.of(LocalDate.of(2026, 8, 9), LocalTime.of(20, 52, 13));
    assertEquals(expectedLocalDateTime6, line.readLocalDateTime(R3.Segment1.DATE_FIELD, R3.Segment1.TIME_FIELD6));
    LocalDateTime expectedLocalDateTime8 = LocalDateTime.of(LocalDate.of(2026, 8, 9), LocalTime.of(20, 52, 14, 560_000_000));
    assertEquals(expectedLocalDateTime8, line.readLocalDateTime(R3.Segment1.DATE_FIELD, R3.Segment1.TIME_FIELD8));

    assertThat(line.readBigDecimal(R3.Segment1.AMOUNT_FIELD, R3.Segment1.EXPONENT_FIELD)).isEqualByComparingTo(new BigDecimal("1234567890.12"));
    assertEquals("x", line.readTrimmedString(R3.Segment1.STRING_FIELD));

    assertEquals(LINE3, mapReadableLineToString(line));
  }

  @Disabled
  @Test
  void objectLayout() throws IOException {
    var path = Path.of("src/test/resources/sample.txt");

    var parser = new FileDefinitionFixedLengthFileParser(FILE_DEFINITION1);
    parser.parseFile(path, file -> {
      file.parseLines((_, _, line) -> {
        ClassLayout layout = ClassLayout.parseInstance(line);
        System.out.println(layout.toPrintable());
      });
    });
  }

}
