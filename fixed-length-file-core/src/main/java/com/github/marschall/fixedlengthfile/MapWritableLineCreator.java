package com.github.marschall.fixedlengthfile;

import java.util.List;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

public final class MapWritableLineCreator implements WritableLineCreator {

  @Override
  public WritableLine writableLineFor(SegmentedRecordDefinition recordDefinition,
      List<SegmentIndicator> segmentIndicators) {
    MapWritableLine line = new MapWritableLine(recordDefinition);
    line.writeString((StringFieldDefinition) recordDefinition.getFields().getFirst(), recordDefinition.getType());
    for (SegmentDefinition segmentDefinition : recordDefinition.getSegmentDefinitions()) {
      SegmentIndicator segmentIndicator = segmentIndicators.get(segmentDefinition.getSegmentIndicatorIndex());
      line.writeSegmentIndicator(segmentDefinition.getSegmentIndicatorField(), segmentIndicator);
    }
    return line;
  }

  @Override
  public WritableLine writableLineFor(FixedLengthRecordDefinition recordDefinition) {
    MapWritableLine line = new MapWritableLine(recordDefinition);
    line.writeString((StringFieldDefinition) recordDefinition.getFields().getFirst(), recordDefinition.getType());
    return line;
  }

}
