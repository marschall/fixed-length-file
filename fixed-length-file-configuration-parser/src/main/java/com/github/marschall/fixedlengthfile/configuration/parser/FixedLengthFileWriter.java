package com.github.marschall.fixedlengthfile.configuration.parser;

import java.util.List;

import com.github.marschall.fixedlengthfile.WritableLineCreator;

public interface FixedLengthFileWriter<T> {

  void open(WritableLineCreator creator);

  void writeItems(WritableLineCreator creator, List<? extends T> items);

  void close(WritableLineCreator creator);

}