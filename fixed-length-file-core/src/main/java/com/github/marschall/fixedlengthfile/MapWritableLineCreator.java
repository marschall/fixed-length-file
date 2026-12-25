package com.github.marschall.fixedlengthfile;

import java.util.List;
import java.util.function.Consumer;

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

  public ReadableLine readableLineFor(FixedLengthRecordDefinition recordDefinition, Consumer<WritableLine> writer) {
    WritableLine line = this.writableLineFor(recordDefinition);
    writer.accept(line);
    return new MapReadableLine(recordDefinition, ((MapWritableLine) line).getValues());
  }

  public ReadableLine readableLineFor(SegmentedRecordDefinition recordDefinition,
      List<SegmentIndicator> segmentIndicators, Consumer<WritableLine> writer) {
    WritableLine line = this.writableLineFor(recordDefinition, segmentIndicators);
    writer.accept(line);
    return new MapReadableLine(recordDefinition, ((MapWritableLine) line).getValues());
  }

}
