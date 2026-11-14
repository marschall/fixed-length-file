package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.List;
import java.util.Objects;

import com.github.marschall.fixedlengthfile.AbstractWritingLineCreator;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;
import com.github.marschall.fixedlengthfile.SegmentIndicator;
import com.github.marschall.fixedlengthfile.WritingLine;

public abstract class AbstractFixedLengthFileWriter<T> {

  private final AbstractWritingLineCreator<?> writingLineCreator;
  private int recordSequenceNumber;

  public AbstractFixedLengthFileWriter(AbstractWritingLineCreator<?> writingLineCreator) {
    this.writingLineCreator = Objects.requireNonNull(writingLineCreator, "writingLineCreator");
  }

  public void open() {
    WritingLine header = this.createHeader();
    this.writeHeader(header);
  }

  public void writeItems(List<? extends T> items) {
    for (T item : items) {
      WritingLine record = this.createRecord(item);
      this.writeRecord(record, item);
    }
  }

  public void close() {
    WritingLine trailer = this.createTrailer();
    this.writeTrailer(trailer);
  }

  abstract WritingLine createHeader();

  abstract void writeHeader(WritingLine header);

  abstract WritingLine createTrailer();

  abstract void writeTrailer(WritingLine trailer);

  abstract WritingLine createRecord(T item);

  abstract void writeRecord(WritingLine record, T item);

  protected WritingLine createLine(SegmentedRecordDefinition recordDefinition, List<SegmentIndicator> segmentIndicators,
      StringFieldDefinition recordField, String recordType,
      UnsignedFieldDefinition recordSequenceField) {
    WritingLine line = this.writingLineCreator.writingLineFor(recordDefinition, segmentIndicators);
    line.writeString(recordField, recordType);
    line.writeUnsignedInt(recordSequenceField, this.recordSequenceNumber++);
    return line;
  }

  protected WritingLine createLine(FixedLengthRecordDefinition recordDefinition,
      StringFieldDefinition recordField, String recordType,
      UnsignedFieldDefinition recordSequenceField) {
    WritingLine line = this.writingLineCreator.writingLineFor(recordDefinition);
    line.writeString(recordField, recordType);
    line.writeUnsignedInt(recordSequenceField, this.recordSequenceNumber++);
    return line;
  }

}
