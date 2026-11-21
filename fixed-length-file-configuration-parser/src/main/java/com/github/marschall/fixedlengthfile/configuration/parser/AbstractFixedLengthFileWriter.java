package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.List;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;
import com.github.marschall.fixedlengthfile.SegmentIndicator;
import com.github.marschall.fixedlengthfile.WritableLine;
import com.github.marschall.fixedlengthfile.WritableLineCreator;

public abstract class AbstractFixedLengthFileWriter<T> implements FixedLengthFileWriter<T> {

  private int recordSequenceNumber;

  public AbstractFixedLengthFileWriter() {
    this.recordSequenceNumber = 0;
  }

  @Override
  public void open(WritableLineCreator creator) {
    WritableLine header = this.createHeader(creator);
    this.writeHeader(header);
  }

  @Override
  public void writeItems(WritableLineCreator creator, List<? extends T> items) {
    for (T item : items) {
      WritableLine record = this.createRecord(creator, item);
      this.writeRecord(record, item);
    }
  }

  @Override
  public void close(WritableLineCreator creator) {
    WritableLine trailer = this.createTrailer(creator);
    this.writeTrailer(trailer);
  }

  abstract WritableLine createHeader(WritableLineCreator creator);

  abstract void writeHeader(WritableLine header);

  abstract WritableLine createTrailer(WritableLineCreator creator);

  abstract void writeTrailer(WritableLine trailer);

  abstract WritableLine createRecord(WritableLineCreator creator, T item);

  abstract void writeRecord(WritableLine record, T item);

  protected WritableLine createLine(WritableLineCreator creator,
      SegmentedRecordDefinition recordDefinition, List<SegmentIndicator> segmentIndicators,
      StringFieldDefinition recordField, String recordType,
      UnsignedFieldDefinition recordSequenceField) {
    WritableLine line = creator.writableLineFor(recordDefinition, segmentIndicators);
    line.writeString(recordField, recordType);
    line.writeUnsignedInt(recordSequenceField, this.recordSequenceNumber++);
    return line;
  }

  protected WritableLine createLine(WritableLineCreator creator,
      FixedLengthRecordDefinition recordDefinition,
      StringFieldDefinition recordField, String recordType,
      UnsignedFieldDefinition recordSequenceField) {
    WritableLine line = creator.writableLineFor(recordDefinition);
    line.writeString(recordField, recordType);
    line.writeUnsignedInt(recordSequenceField, this.recordSequenceNumber++);
    return line;
  }

}
