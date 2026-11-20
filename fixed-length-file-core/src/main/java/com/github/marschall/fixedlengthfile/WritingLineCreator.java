package com.github.marschall.fixedlengthfile;

import java.util.List;

import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

public interface WritingLineCreator<W extends AbstractWritingLine> {

  W writingLineFor(SegmentedRecordDefinition recordDefinition, List<SegmentIndicator> segmentIndicators);

  W writingLineFor(FixedLengthRecordDefinition recordDefinition);

}