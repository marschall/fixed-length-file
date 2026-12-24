package com.github.marschall.fixedlengthfile;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.SignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;
import com.github.marschall.fixedlengthfile.SegmentOffsets.NoSegment;

public final class MapReadableLine extends AbstractReadableLine {

  private final Map<FieldDefinition, Object> values;
  private final Map<FieldDefinition, Object> delegateValues;
  private final RecordDefinition recordDefinition;
  private SegmentOffsets segmentOffsets;

  public MapReadableLine(RecordDefinition recordDefinition, Map<FieldDefinition, Object> values) {
    this.recordDefinition = Objects.requireNonNull(recordDefinition, "recordDefinition");
    this.values = Objects.requireNonNull(values, "values");
    this.delegateValues = buildDelegateValues(this.values);
  }

  private static Map<FieldDefinition, Object> buildDelegateValues(Map<FieldDefinition, Object> values) {
    Map<FieldDefinition, Object> delegateValues = new HashMap<>();
    for (Map.Entry<FieldDefinition, Object> entry : values.entrySet()) {
      var fieldDefinition = entry.getKey();
      var value = entry.getValue();
      if (fieldDefinition instanceof SegmentFieldDefinition segmentFieldDefinition) {
        delegateValues.put(segmentFieldDefinition.getDelegate(), value);
      }
    }
    return delegateValues;
  }

  @Override
  public int readUnsignedInt(UnsignedFieldDefinition field) {
    Object value = this.values.get(field);
    if (value != null) {
      return (Integer) value;
    }
    return 0;
  }

  @Override
  protected int readUnsignedInt(int segmentStart, UnsignedFieldDefinition delegate) {
    Object value = this.delegateValues.get(delegate);
    if (value != null) {
      return (Integer) value;
    }
    return 0;
  }

  @Override
  public long readUnsignedLong(UnsignedFieldDefinition field) {
    Object value = this.values.get(field);
    if (value != null) {
      return (Long) value;
    }
    return 0L;
  }
  
  @Override
  protected long readUnsignedLong(int segmentStart, UnsignedFieldDefinition delegate) {
    Object value = this.delegateValues.get(delegate);
    if (value != null) {
      return (Long) value;
    }
    return 0L;
  }

  @Override
  public String readTrimmedString(StringFieldDefinition field) {
    Object value = this.values.get(field);
    if (value != null) {
      return (String) value;
    }
    return "";
  }
  
  @Override
  protected String readTrimmedString(int segmentStart, StringFieldDefinition delegate) {
    Object value = this.delegateValues.get(delegate);
    if (value != null) {
      return (String) value;
    }
    return "";
  }

  @Override
  public SegmentIndicator readSegmentIndicator(StringFieldDefinition field) {
    Object value = this.values.get(field);
    if (value != null) {
      return SegmentIndicator.fromChar(((String) value).charAt(0));
    }
    return SegmentIndicator.ABSENT;
  }

  @Override
  public int getLength() {
    return switch (this.recordDefinition) {
      case FixedLengthRecordDefinition fixed -> fixed.getBaseLength();
      case SegmentedRecordDefinition segmented -> segmented.computeRecordLength(getSegmentOffsets());
    };
  }

  @Override
  public Reader asReader() {
    int length = this.getLength();
    var charArrayWritableLine = newCharArrayWritableLine(length);
    for (Entry<FieldDefinition, Object> entry : this.values.entrySet()) {
      switch (entry.getKey()) {
        case UnsignedFieldDefinition unsignedDefinition -> {
          switch (entry.getValue()) {
             case Integer i -> charArrayWritableLine.writeUnsignedInt(unsignedDefinition, i);
             case Long l -> charArrayWritableLine.writeUnsignedLong(unsignedDefinition, l);
             default -> throw new IllegalArgumentException("unsupported type");
          };
          
        }
        case SignedFieldDefinition _ -> throw new UnsupportedOperationException("singed not yet implemented");
        case StringFieldDefinition stringDefinition -> charArrayWritableLine.writeString(stringDefinition, (String) entry.getValue());
        case SegmentFieldDefinition<?> segmentDefinition -> {
          switch (segmentDefinition.getDelegate()) {
            case UnsignedFieldDefinition _ -> {
              switch (entry.getValue()) {
                 case Integer i -> charArrayWritableLine.writeUnsignedInt((SegmentFieldDefinition<UnsignedFieldDefinition>) segmentDefinition, i);
                 case Long l -> charArrayWritableLine.writeUnsignedLong((SegmentFieldDefinition<UnsignedFieldDefinition>) segmentDefinition, l);
                 default -> throw new IllegalArgumentException("unsupported segment type");
              };
              
            }
            case SignedFieldDefinition _ -> throw new UnsupportedOperationException("singed not yet implemented");
            case StringFieldDefinition _ -> charArrayWritableLine.writeString((SegmentFieldDefinition<StringFieldDefinition>) segmentDefinition, (String) entry.getValue());
          };
        }
      };
    }
    StringWriter writer = new StringWriter(length + 2);
    try {
      charArrayWritableLine.exportTo(writer);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    String lineWithCrLf = writer.toString();
    return new StringReader(lineWithCrLf.substring(0, length));
  }

  private CharArrayWritableLine newCharArrayWritableLine(int length) {
    // ensure line initialization
    var writableLineCreator = new CharArrayWritableLineCreator();
    return (CharArrayWritableLine) switch(this.recordDefinition) {
      case FixedLengthRecordDefinition fixed -> writableLineCreator.writableLineFor(fixed);
      case SegmentedRecordDefinition regmented -> writableLineCreator.writableLineFor(regmented, getSegmentOffsets().toSegmentIndicators());
    };
  }

  @Override
  protected SegmentOffsets getSegmentOffsets() {
    if (this.segmentOffsets == null) {
        this.segmentOffsets = switch (this.recordDefinition) {
          case FixedLengthRecordDefinition _ -> NoSegment.INSTANCE;
          case SegmentedRecordDefinition segmented -> readSegmentOffsets(segmented);
      };
    }
    return this.segmentOffsets;
  }

}
