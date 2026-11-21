package com.github.marschall.fixedlengthfile;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

class BcnrTests {
  
  static final int[] POWERS_OF_10 = {1,
      10,
      100,
      1_000,
      10_000,
      100_000,
      1_000_000,
      10_000_000,
      100_000_000,
      1_000_000_000};
  
  static int pow10(int pow) {
    return POWERS_OF_10[pow];
  }

  @Test
  void test_getBcnr_old() {
    assertEquals(1, getBcnr_old("1"));
    assertEquals(12, getBcnr_old("12"));
    assertEquals(123, getBcnr_old("123"));
    assertEquals(1234, getBcnr_old("1234"));
    assertEquals(12345, getBcnr_old("12345"));
    assertEquals(123456, getBcnr_old("123456"));


    assertEquals(1, getBcnr_old("00001"));
    assertEquals(1, getBcnr_old("000001"));
    assertEquals(10, getBcnr_old("000010"));
    assertEquals(10000, getBcnr_old("100000"));
    assertEquals(1234500001, getBcnr_old("1234500001"));
    assertEquals(1234560000, getBcnr_old("1234560000"));
    assertEquals(12345, getBcnr_old("12345"));
  }

  @Test
  void test_getBcnr_new() {
    assertEquals(1, getBcnr_new("1"));
    assertEquals(12, getBcnr_new("12"));
    assertEquals(123, getBcnr_new("123"));
    assertEquals(1234, getBcnr_new("1234"));
    assertEquals(12345, getBcnr_new("12345"));
    assertEquals(123456, getBcnr_new("123456"));


    assertEquals(1, getBcnr_new("00001"));
    assertEquals(1, getBcnr_new("000001"));
    assertEquals(10, getBcnr_new("000010"));
    assertEquals(10000, getBcnr_new("100000"));
    assertEquals(1234500001, getBcnr_new("1234500001"));
    assertEquals(1234560000, getBcnr_new("1234560000"));
    assertEquals(12345, getBcnr_new("12345"));
  }
  
  private static Integer getBcnr_old(String field) {
    // KT59
    Integer bcnr = Integer.parseInt(field);

    if (bcnr != null && bcnr.toString().length() > 5 && StringUtils.containsOnly(bcnr.toString().substring(5), "0")) {
      return Integer.valueOf(bcnr.toString().substring(0, 5));
    }

    return bcnr;
  }
  
  private static int getBcnr_new(String field) {
    // KT59
    int bcnr = Integer.parseInt(field);
    
    if (bcnr >= 100_000) {
      int digits = AbstractWritableLine.digits(bcnr);
      int trailingZeros = countTrailingZeroes(bcnr);
      // ddddd0000000000000000
      if (trailingZeros >= (digits - 5)) {
        bcnr = bcnr / pow10(digits - 5);
      }
    }
    return bcnr;
  }
  
  static int countTrailingZeroes(int i) {
    int remainder = i;
    int count = 0;

    while (remainder % 10 == 0 && remainder != 0) {
        count++;
        remainder /= 10;
    }

    return count;
}

}
