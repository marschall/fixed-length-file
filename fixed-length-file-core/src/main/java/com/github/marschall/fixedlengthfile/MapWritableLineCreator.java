package com.github.marschall.fixedlengthfile;

import java.util.List;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

public final class MapWritableLineCreator implements WritableLineCreator {

  @Override
  public WritableLine writableLineFor(SegmentedRecordDefinition recordDefinition,
      List<SegmentIndicator> segmentIndicators) {
    // segment indicators missing
    MapWritableLine line = new MapWritableLine();
    line.writeString((StringFieldDefinition) recordDefinition.getFields().getFirst(), recordDefinition.getType());
    return line;
  }

  @Override
  public WritableLine writableLineFor(FixedLengthRecordDefinition recordDefinition) {
    MapWritableLine line = new MapWritableLine();
    line.writeString((StringFieldDefinition) recordDefinition.getFields().getFirst(), recordDefinition.getType());
    return line;
  }

}
