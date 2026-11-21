package com.github.marschall.fixedlengthfile;

interface InitializableLine {

  void writePaddingNumber(int offset, int padding);

  void writePaddingString(int offset, int padding);

}