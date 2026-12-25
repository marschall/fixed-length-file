package com.github.marschall.fixedlengthfile;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition.TrimmedStringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.SegmentFieldDefinition;

final class SegmentedFieldBuilder {

  private int offset;
  private int segmentIndex;

  SegmentedFieldBuilder() {
    this.offset = 0;
    this.segmentIndex = 0;
  }
  
  SegmentFieldDefinition<StringFieldDefinition> buildTrimmedStringField(String name, int length) {
    SegmentFieldDefinition<StringFieldDefinition> field = new SegmentFieldDefinition<>(this.segmentIndex,
        new TrimmedStringFieldDefinition(name, length, this.offset));
    this.offset += length;
    return field;
  }

  SegmentFieldDefinition<UnsignedFieldDefinition> buildUnsignedField(String name, int length) {
    SegmentFieldDefinition<UnsignedFieldDefinition> field = new SegmentFieldDefinition<>(this.segmentIndex,
        new UnsignedFieldDefinition(name, length, this.offset));
    this.offset += length;
    return field;
  }

}
