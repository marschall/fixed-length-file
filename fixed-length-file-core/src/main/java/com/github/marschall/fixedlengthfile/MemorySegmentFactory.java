package com.github.marschall.fixedlengthfile;

import java.io.IOException;
import java.lang.foreign.MemorySegment;

@FunctionalInterface
public interface MemorySegmentFactory {
  
  MemorySegment newMemorySegment(int size) throws IOException;

}
