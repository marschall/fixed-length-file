package com.github.marschall.fixedlengthfile;

import java.util.List;

import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.RecordDefinition.SegmentedRecordDefinition;

public interface WritableLineCreator {

  WritableLine writableLineFor(SegmentedRecordDefinition recordDefinition, List<SegmentIndicator> segmentIndicators);

  WritableLine writableLineFor(FixedLengthRecordDefinition recordDefinition);

}