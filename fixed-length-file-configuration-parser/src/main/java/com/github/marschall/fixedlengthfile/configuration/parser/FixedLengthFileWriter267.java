package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.Collections;
import java.util.List;

import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;
import com.github.marschall.fixedlengthfile.SegmentIndicator;
import com.github.marschall.fixedlengthfile.WritableLine;
import com.github.marschall.fixedlengthfile.WritableLineCreator;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition267.HD;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition267.KT;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition267.TR;

public class FixedLengthFileWriter267 extends AbstractFixedLengthFileWriter<Object> {

  private final FixedLengthRecordDefinition headerDefinition;
  private final FixedLengthRecordDefinition trailerDefinition;
  private final SegmentedRecordDefinition ktDefinition;
  private final List<SegmentIndicator> noSegments;

  public FixedLengthFileWriter267() {
    this.headerDefinition = (FixedLengthRecordDefinition) InterfaceDefinition267.HD.definition();
    this.ktDefinition = (SegmentedRecordDefinition) InterfaceDefinition267.KT.definition();
    this.trailerDefinition = (FixedLengthRecordDefinition) InterfaceDefinition267.TR.definition();
    this.noSegments = Collections.nCopies(this.ktDefinition.getSegmentDefinitions().size(), SegmentIndicator.ABSENT);
  }

  @Override
  WritableLine createHeader(WritableLineCreator creator) {
    return this.createLine(creator, this.headerDefinition, HD.H01, "HD", HD.H02);
  }

  @Override
  WritableLine createTrailer(WritableLineCreator creator) {
    return this.createLine(creator, this.trailerDefinition, TR.T01, "TR", TR.T02);
  }
  
  private WritableLine createKt(WritableLineCreator creator, List<SegmentIndicator> segmentIndicators) {
    return this.createLine(creator, this.ktDefinition, segmentIndicators, KT.KT01, "KT", KT.KT02);
  }

  @Override
  void writeHeader(WritableLine header) {
    header.writeString(HD.H12, "267");
  }

  @Override
  void writeTrailer(WritableLine trailer) {
    
  }

  @Override
  WritableLine createRecord(WritableLineCreator creator, Object item) {
    return this.createKt(creator, this.noSegments);
  }

  @Override
  void writeRecord(WritableLine record, Object item) {
  }

}
