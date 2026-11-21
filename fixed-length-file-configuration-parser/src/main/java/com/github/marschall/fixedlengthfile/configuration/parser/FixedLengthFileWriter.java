package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.List;

import com.github.marschall.fixedlengthfile.WritingLineCreator;

public interface FixedLengthFileWriter<T> {

  void open(WritingLineCreator creator);

  void writeItems(WritingLineCreator creator, List<? extends T> items);

  void close(WritingLineCreator creator);

}