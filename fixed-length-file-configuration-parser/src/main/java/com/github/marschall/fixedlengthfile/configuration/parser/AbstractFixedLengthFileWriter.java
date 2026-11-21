package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.List;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;
import com.github.marschall.fixedlengthfile.SegmentIndicator;
import com.github.marschall.fixedlengthfile.WritingLine;
import com.github.marschall.fixedlengthfile.WritingLineCreator;

public abstract class AbstractFixedLengthFileWriter<T> implements FixedLengthFileWriter<T> {

  private int recordSequenceNumber;

  public AbstractFixedLengthFileWriter() {
    this.recordSequenceNumber = 0;
  }

  @Override
  public void open(WritingLineCreator creator) {
    WritingLine header = this.createHeader(creator);
    this.writeHeader(header);
  }

  @Override
  public void writeItems(WritingLineCreator creator, List<? extends T> items) {
    for (T item : items) {
      WritingLine record = this.createRecord(creator, item);
      this.writeRecord(record, item);
    }
  }

  @Override
  public void close(WritingLineCreator creator) {
    WritingLine trailer = this.createTrailer(creator);
    this.writeTrailer(trailer);
  }

  abstract WritingLine createHeader(WritingLineCreator creator);

  abstract void writeHeader(WritingLine header);

  abstract WritingLine createTrailer(WritingLineCreator creator);

  abstract void writeTrailer(WritingLine trailer);

  abstract WritingLine createRecord(WritingLineCreator creator, T item);

  abstract void writeRecord(WritingLine record, T item);

  protected WritingLine createLine(WritingLineCreator creator,
      SegmentedRecordDefinition recordDefinition, List<SegmentIndicator> segmentIndicators,
      StringFieldDefinition recordField, String recordType,
      UnsignedFieldDefinition recordSequenceField) {
    WritingLine line = creator.writingLineFor(recordDefinition, segmentIndicators);
    line.writeString(recordField, recordType);
    line.writeUnsignedInt(recordSequenceField, this.recordSequenceNumber++);
    return line;
  }

  protected WritingLine createLine(WritingLineCreator creator,
      FixedLengthRecordDefinition recordDefinition,
      StringFieldDefinition recordField, String recordType,
      UnsignedFieldDefinition recordSequenceField) {
    WritingLine line = creator.writingLineFor(recordDefinition);
    line.writeString(recordField, recordType);
    line.writeUnsignedInt(recordSequenceField, this.recordSequenceNumber++);
    return line;
  }

}
