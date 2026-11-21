package com.github.marschall.fixedlengthfile;

import java.util.List;

import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

public interface WritingLineCreator {

  WritingLine writingLineFor(SegmentedRecordDefinition recordDefinition, List<SegmentIndicator> segmentIndicators);

  WritingLine writingLineFor(FixedLengthRecordDefinition recordDefinition);

}