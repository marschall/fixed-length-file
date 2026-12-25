package com.github.marschall.fixedlengthfile;

import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.StringFieldDefinition.TrimmedStringFieldDefinition;
import com.github.marschall.fixedlengthfile.FieldDefinition.OffsetFieldDefinition.UnsignedFieldDefinition;

final class FieldBuilder {

  private int offset;

  FieldBuilder() {
    this.offset = 0;
  }
  
  StringFieldDefinition buildTrimmedStringField(String name, int length) {
    StringFieldDefinition field = new TrimmedStringFieldDefinition(name, length, this.offset);
    this.offset += length;
    return field;
  }

  UnsignedFieldDefinition buildUnsignedField(String name, int length) {
    UnsignedFieldDefinition field = new UnsignedFieldDefinition(name, length, this.offset);
    this.offset += length;
    return field;
  }

}
