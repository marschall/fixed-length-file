package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.Collections;
import java.util.List;

import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;
import com.github.marschall.fixedlengthfile.SegmentIndicator;
import com.github.marschall.fixedlengthfile.WritingLine;
import com.github.marschall.fixedlengthfile.WritingLineCreator;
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
  WritingLine createHeader(WritingLineCreator creator) {
    return this.createLine(creator, this.headerDefinition, HD.H01, "HD", HD.H02);
  }

  @Override
  WritingLine createTrailer(WritingLineCreator creator) {
    return this.createLine(creator, this.trailerDefinition, TR.T01, "TR", TR.T02);
  }
  
  private WritingLine createKt(WritingLineCreator creator, List<SegmentIndicator> segmentIndicators) {
    return this.createLine(creator, this.ktDefinition, segmentIndicators, KT.KT01, "KT", KT.KT02);
  }

  @Override
  void writeHeader(WritingLine header) {
    header.writeString(HD.H12, "267");
  }

  @Override
  void writeTrailer(WritingLine trailer) {
    
  }

  @Override
  WritingLine createRecord(WritingLineCreator creator, Object item) {
    return this.createKt(creator, this.noSegments);
  }

  @Override
  void writeRecord(WritingLine record, Object item) {
  }


}
