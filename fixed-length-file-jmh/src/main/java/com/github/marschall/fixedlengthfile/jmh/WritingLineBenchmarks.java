package com.github.marschall.fixedlengthfile.jmh;

import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import com.github.marschall.fixedlengthfile.ByteArrayWritingLineCreator;
import com.github.marschall.fixedlengthfile.CharArrayWritingLineCreator;
import com.github.marschall.fixedlengthfile.RecordDefinition.FixedLengthRecordDefinition;
import com.github.marschall.fixedlengthfile.WritingLine;
import com.github.marschall.fixedlengthfile.configuration.parser.InterfaceDefinition267;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
public class WritingLineBenchmarks {

  private CharArrayWritingLineCreator charArrayWritingLineCreator;
  private ByteArrayWritingLineCreator byteArrayWritingLineCreator;
  private FixedLengthRecordDefinition recordDefinition;

  @Setup
  public void setUp() {
    this.recordDefinition = (FixedLengthRecordDefinition) InterfaceDefinition267.HD.definition();
    this.charArrayWritingLineCreator = new CharArrayWritingLineCreator();
    this.byteArrayWritingLineCreator = new ByteArrayWritingLineCreator();
  }
  
  @Benchmark
  public WritingLine charArrayWritingLine() {
    return this.charArrayWritingLineCreator.writingLineFor(this.recordDefinition);
  }
  
  @Benchmark
  public WritingLine byteArrayWritingLine() {
    return this.byteArrayWritingLineCreator.writingLineFor(this.recordDefinition);
  }

}
