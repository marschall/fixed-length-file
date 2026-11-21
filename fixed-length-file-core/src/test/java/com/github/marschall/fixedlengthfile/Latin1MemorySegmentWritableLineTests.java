package com.github.marschall.fixedlengthfile;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.lang.foreign.MemorySegment;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition.TrimmedStringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;

class Latin1MemorySegmentWritableLineTests {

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
      FIELD3 = new TrimmedStringFieldDefinition("FIELD-3", 6, FIELD2.getOffset() + FIELD1.getLength());
      FIELD6 = new UnsignedFieldDefinition("FIELD-6", 2, FIELD3.getOffset() + FIELD3.getLength());
      FIELD7 = new UnsignedFieldDefinition("FIELD-7", 2, FIELD6.getOffset() + FIELD6.getLength());
    }

    static RecordDefinition definition() {
      return new FixedLengthRecordDefinition("R", List.of(TYPE, FIELD1, FIELD2, FIELD3, FIELD6, FIELD7));
    }

  }

  private static String writeLine(Consumer<WritableLine> lineConsumer) {
    FixedLengthRecordDefinition recordDefinition = (FixedLengthRecordDefinition) R.definition();

    byte[] target = new byte[recordDefinition.getMaximumLength() + 2];
    MemorySegment segment = MemorySegment.ofArray(target);
    MemorySegmentFactory segmentFactory = size -> segment.asSlice(0L, size);
    var lineCreator = new Latin1MemorySegmentWritableLineCreator(segmentFactory);
    var line = lineCreator.writableLineFor(recordDefinition);

    lineConsumer.accept(line);

    return new String(target, ISO_8859_1);
  }

  @Test
  void writeFirstLine() throws IOException {
    String actual = writeLine(line -> {
      line.writeString(R.FIELD1, "Fi\u00E9ld1");
      line.writeString(R.FIELD2, "Fi\u00E9ld");
      line.writeString(R.FIELD3, null);
      line.writeUnsignedInt(R.FIELD6, 12);
      line.writeUnsignedInt(R.FIELD7, 3);
    });

    assertEquals("RFi\u00E9ld1Fi\u00E9ld       1203\r\n", actual);
  }

}
