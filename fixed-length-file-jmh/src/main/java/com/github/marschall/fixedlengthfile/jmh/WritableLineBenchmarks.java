package com.github.marschall.fixedlengthfile.jmh;

import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import com.github.marschall.fixedlengthfile.ByteArrayWritableLineCreator;
import com.github.marschall.fixedlengthfile.CharArrayWritableLineCreator;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.WritableLine;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition267;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
public class WritableLineBenchmarks {

  private CharArrayWritableLineCreator charArrayWritableLineCreator;
  private ByteArrayWritableLineCreator byteArrayWritableLineCreator;
  private FixedLengthRecordDefinition recordDefinition;

  @Setup
  public void setUp() {
    this.recordDefinition = (FixedLengthRecordDefinition) InterfaceDefinition267.HD.definition();
    this.charArrayWritableLineCreator = new CharArrayWritableLineCreator();
    this.byteArrayWritableLineCreator = new ByteArrayWritableLineCreator();
  }
  
  @Benchmark
  public WritableLine charArrayWritableLine() {
    return this.charArrayWritableLineCreator.writableLineFor(this.recordDefinition);
  }
  
  @Benchmark
  public WritableLine byteArrayWritableLine() {
    return this.byteArrayWritableLineCreator.writableLineFor(this.recordDefinition);
  }

}
