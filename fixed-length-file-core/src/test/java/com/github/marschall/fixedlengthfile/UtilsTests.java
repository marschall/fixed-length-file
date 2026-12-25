package com.github.marschall.fixedlengthfile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UtilsTests {

  @Test
  void toPositiveShortExact_valid() {
    assertEquals(0, Utils.toPositiveShortExact(0));
    assertEquals(1, Utils.toPositiveShortExact(1));
    assertEquals(Short.MAX_VALUE - 1, Utils.toPositiveShortExact(Short.MAX_VALUE - 1));
    assertEquals(Short.MAX_VALUE, Utils.toPositiveShortExact(Short.MAX_VALUE));
  }

  @Test
  void toPositiveShortExact_invalid() {
    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(-1));

    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Short.MAX_VALUE + 1));
    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Short.MIN_VALUE + 1));
    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Short.MIN_VALUE));
    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Short.MIN_VALUE - 1));

    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Integer.MAX_VALUE));
    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Integer.MAX_VALUE - 1));
    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Integer.MIN_VALUE + 1));
    assertThrows(IllegalArgumentException.class, () -> Utils.toPositiveShortExact(Integer.MAX_VALUE));
  }

  @Test
  void digits_int() {
    assertEquals(1, Utils.digits(0));
    assertEquals(1, Utils.digits(1));
    assertEquals(1, Utils.digits(9));

    assertEquals(2, Utils.digits(10));
    assertEquals(2, Utils.digits(99));

    assertEquals(3, Utils.digits(100));
    assertEquals(3, Utils.digits(101));
    assertEquals(3, Utils.digits(999));

    assertEquals(4, Utils.digits(1000));
    assertEquals(4, Utils.digits(1001));
    assertEquals(4, Utils.digits(9999));

    assertEquals(7, Utils.digits(1_000_000));
    assertEquals(7, Utils.digits(9_999_999));

    assertEquals(8, Utils.digits(10_000_000));
    assertEquals(8, Utils.digits(99_999_999));

    assertEquals(9, Utils.digits(100_000_000));
    assertEquals(9, Utils.digits(900_000_000));
    assertEquals(10, Utils.digits(Integer.MAX_VALUE));
  }

  @Test
  void digits_long() {
    assertEquals(1, Utils.digits(0L));
    assertEquals(1, Utils.digits(1L));
    assertEquals(1, Utils.digits(9L));

    assertEquals(2, Utils.digits(10L));
    assertEquals(2, Utils.digits(99L));

    assertEquals(3, Utils.digits(100L));
    assertEquals(3, Utils.digits(101L));
    assertEquals(3, Utils.digits(999L));

    assertEquals(4, Utils.digits(1_000L));
    assertEquals(4, Utils.digits(1_001L));
    assertEquals(4, Utils.digits(9_999L));

    assertEquals(7, Utils.digits(1_000_000L));
    assertEquals(7, Utils.digits(9_999_999L));

    assertEquals(8, Utils.digits(10_000_000L));
    assertEquals(8, Utils.digits(99_999_999L));

    assertEquals(9, Utils.digits(100_000_000L));
    assertEquals(9, Utils.digits(999_999_999L));
    assertEquals(10, Utils.digits((long) Integer.MAX_VALUE));

    assertEquals(11, Utils.digits(10_000_000_000L));
    assertEquals(11, Utils.digits(99_999_999_999L));
    
    assertEquals(19, Utils.digits(Long.MAX_VALUE));
  }

}
