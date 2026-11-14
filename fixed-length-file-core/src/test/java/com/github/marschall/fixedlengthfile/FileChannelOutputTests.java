package com.github.marschall.fixedlengthfile;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.file.StandardOpenOption.WRITE;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.ValueLayout;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class FileChannelOutputTests {

  private static final byte CR = 13;
  private static final byte LF = 10;

  private static final int LETTER_COUNT = 5;

  @Test
  void test() throws IOException {
    Path tempFile = Files.createTempFile("writev_", ".txt");
    try (var arena = Arena.ofConfined();
         FileChannel channel = FileChannel.open(tempFile, WRITE)) {
      
      try (var output = new FileChannelOutput(10, 4096, channel, arena)) {
        for (char c = 'a'; c <= 'z'; c++) {
          writeLine(c, output);
        }
      }
      assertThat(tempFile).hasContent(
          """
          aaaaa\r
          bbbbb\r
          ccccc\r
          ddddd\r
          eeeee\r
          fffff\r
          ggggg\r
          hhhhh\r
          iiiii\r
          jjjjj\r
          kkkkk\r
          lllll\r
          mmmmm\r
          nnnnn\r
          ooooo\r
          ppppp\r
          qqqqq\r
          rrrrr\r
          sssss\r
          ttttt\r
          uuuuu\r
          vvvvv\r
          wwwww\r
          xxxxx\r
          yyyyy\r
          zzzzz\r
          """
          );
      
    } finally {
      Files.delete(tempFile);
    }
  }

  private static void writeLine(char c, FileChannelOutput output) throws IOException {
    var segment = output.getMemorySegment(LETTER_COUNT + 2); // cr lf
    segment.setString(0L, Character.toString(c).repeat(LETTER_COUNT), ISO_8859_1); // will write terminating 0
    segment.set(ValueLayout.JAVA_BYTE, LETTER_COUNT, CR);
    segment.set(ValueLayout.JAVA_BYTE, LETTER_COUNT + 1, LF);
    
  }

}
