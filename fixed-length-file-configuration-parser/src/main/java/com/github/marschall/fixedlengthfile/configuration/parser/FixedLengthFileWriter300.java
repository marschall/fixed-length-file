package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.Collections;
import java.util.List;

import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;
import com.github.marschall.fixedlengthfile.SegmentIndicator;
import com.github.marschall.fixedlengthfile.WritableLine;
import com.github.marschall.fixedlengthfile.WritableLineCreator;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition300.D1;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition300.D3;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition300.HD;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition300.TR;

public class FixedLengthFileWriter300 extends AbstractFixedLengthFileWriter<Object> {

  private final FixedLengthRecordDefinition headerDefinition;
  private final FixedLengthRecordDefinition trailerDefinition;
  private final SegmentedRecordDefinition d1Definition;
  private final FixedLengthRecordDefinition d3Definition;
  private final List<SegmentIndicator> noSegments;

  public FixedLengthFileWriter300() {
    this.headerDefinition = (FixedLengthRecordDefinition) HD.definition();
    this.d1Definition = (SegmentedRecordDefinition) D1.definition();
    this.d3Definition = (FixedLengthRecordDefinition) D3.definition();
    this.trailerDefinition = (FixedLengthRecordDefinition) TR.definition();
    this.noSegments = Collections.nCopies(this.d1Definition.getSegmentDefinitions().size(), SegmentIndicator.ABSENT);
  }

  @Override
  WritableLine createHeader(WritableLineCreator creator) {
    return this.createLine(creator, this.headerDefinition, HD.H01, "HD", HD.H06);
  }

  @Override
  WritableLine createTrailer(WritableLineCreator creator) {
    return this.createLine(creator, this.trailerDefinition, TR.T01, "TR", TR.T06);
  }
  
  private WritableLine createD1(WritableLineCreator creator, List<SegmentIndicator> segmentIndicators) {
    return this.createLine(creator, this.d1Definition, segmentIndicators, D1.D01, "D1", D1.D06);
  }

  @Override
  void writeHeader(WritableLine header) {
    header.writeUnsignedInt(HD.H05, 1);
    header.writeString(HD.H02, "3.0");
  }

  @Override
  void writeTrailer(WritableLine trailer) {
    trailer.writeUnsignedInt(TR.T05, 1);
    
  }

  @Override
  WritableLine createRecord(WritableLineCreator creator, Object item) {
    return this.createD1(creator, this.noSegments);
  }

  @Override
  void writeRecord(WritableLine record, Object item) {
    record.writeUnsignedInt(D1.D05, 1);
  }

}
