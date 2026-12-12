package com.github.marschall.fixedlengthfile;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.function.IntFunction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SegmentIndicatorList4Tests {

  private List<SegmentIndicator> list;
  private List<SegmentIndicator> reference;

  @BeforeEach
  void setUp() {
    this.list = SegmentIndicatorList4.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.ABSENT);
    this.reference = List.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.ABSENT);
  }

  @Test
  void size() {
    assertEquals(4, this.list.size());
  }

  @Test
  void isEmpty() {
    assertFalse( this.list.isEmpty());
  }

  @Test
  void get() {
    assertSame(SegmentIndicator.PRESENT, this.list.get(0));
    assertSame(SegmentIndicator.SPACES, this.list.get(1));
    assertSame(SegmentIndicator.SPACES, this.list.get(2));
    assertSame(SegmentIndicator.ABSENT, this.list.get(3));
  }

  @Test
  void indexOf() {
    assertEquals(-1, this.list.indexOf(null));
    assertEquals(-1, this.list.indexOf("ABSENT"));
    assertEquals(0, this.list.indexOf(SegmentIndicator.PRESENT));
    assertEquals(1, this.list.indexOf(SegmentIndicator.SPACES));
    assertEquals(3, this.list.indexOf(SegmentIndicator.ABSENT));


    List<SegmentIndicator> notEveryValue = SegmentIndicatorList4.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.PRESENT);
    assertEquals(-1, notEveryValue.indexOf(SegmentIndicator.ABSENT));
  }

  @Test
  void lastIndexOf() {
    assertEquals(-1, this.list.lastIndexOf(null));
    assertEquals(-1, this.list.lastIndexOf("ABSENT"));
    assertEquals(0, this.list.lastIndexOf(SegmentIndicator.PRESENT));
    assertEquals(2, this.list.lastIndexOf(SegmentIndicator.SPACES));
    assertEquals(3, this.list.lastIndexOf(SegmentIndicator.ABSENT));
  }

  @Test
  void contains() {
    assertTrue(this.list.contains(SegmentIndicator.PRESENT));
    assertTrue(this.list.contains(SegmentIndicator.ABSENT));
    assertTrue(this.list.contains(SegmentIndicator.SPACES));
    assertFalse(this.list.contains("SPACES"));

    List<SegmentIndicator> notEveryValue = SegmentIndicatorList4.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.PRESENT);
    assertFalse(notEveryValue.contains(SegmentIndicator.ABSENT));

    notEveryValue = SegmentIndicatorList4.of(SegmentIndicator.ABSENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.ABSENT);
    assertFalse(notEveryValue.contains(SegmentIndicator.PRESENT));

    notEveryValue = SegmentIndicatorList4.of(SegmentIndicator.PRESENT, SegmentIndicator.ABSENT, SegmentIndicator.ABSENT, SegmentIndicator.PRESENT);
    assertFalse(notEveryValue.contains(SegmentIndicator.SPACES));
  }

  @Test
  void containsAll() {
    assertTrue(this.list.containsAll(EnumSet.allOf(SegmentIndicator.class)));

    List<SegmentIndicator> notEveryValue = SegmentIndicatorList4.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.PRESENT);
    assertFalse(notEveryValue.containsAll(EnumSet.allOf(SegmentIndicator.class)));
  }

  @Test
  void testToArray() {
    assertArrayEquals(this.reference.toArray(), this.list.toArray());
    IntFunction<SegmentIndicator[]> generator = SegmentIndicator[]::new;
    assertArrayEquals(this.reference.toArray(generator), this.list.toArray(generator));
  }

  @Test
  void testToString() {
    assertEquals("[PRESENT, SPACES, SPACES, ABSENT]", this.list.toString());
    assertEquals(this.reference.toString(), this.list.toString());
  }

  @Test
  void testHashCode() {
    assertEquals(this.reference.hashCode(), this.list.hashCode());
  }

  @Test
  void testEquals() {
    assertEquals(this.reference, this.list);
    assertEquals(this.list, this.reference);
    assertEquals(this.list, this.list);
    assertNotEquals(this.list, this.reference.subList(0, 2));
    assertNotEquals(this.list, List.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.PRESENT));
    assertNotEquals(this.list, SegmentIndicatorList4.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.PRESENT));
    assertNotEquals(this.list, EnumSet.of(SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.PRESENT));
    assertNotEquals(this.list, "[PRESENT, SPACES, SPACES, ABSENT]");
  }

  @Test
  void toArrayWithArray() {
    SegmentIndicator[] input = new SegmentIndicator[4];
    SegmentIndicator[] output = this.list.toArray(input);
    assertSame(input, output);
    assertArrayEquals(new SegmentIndicator[] {SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.ABSENT}, output);

    input = new SegmentIndicator[5];
    input[4] = SegmentIndicator.ABSENT;
    output = this.list.toArray(input);
    assertSame(input, output);
    assertArrayEquals(new SegmentIndicator[] {SegmentIndicator.PRESENT, SegmentIndicator.SPACES, SegmentIndicator.SPACES, SegmentIndicator.ABSENT, null}, output);
  }

  @Test
  void allZeros() {
    SegmentIndicator low = SegmentIndicator.values()[0];
    SegmentIndicator high = SegmentIndicator.values()[SegmentIndicator.values().length - 1];
    List<SegmentIndicator> allLows = SegmentIndicatorList4.of(low, low, low, low);

    assertTrue(allLows.contains(low));
    assertFalse(allLows.contains(high));
    assertEquals(0, allLows.indexOf(low));
    assertEquals(3, allLows.lastIndexOf(low));
    assertEquals(-1, allLows.indexOf(high));
    assertEquals(-1, allLows.lastIndexOf(high));
  }

  @Test
  void allOnes() {
    SegmentIndicator low = SegmentIndicator.values()[0];
    SegmentIndicator high = SegmentIndicator.values()[SegmentIndicator.values().length - 1];
    List<SegmentIndicator> allHighs = SegmentIndicatorList4.of(high, high, high, high);

    assertTrue(allHighs.contains(high));
    assertFalse(allHighs.contains(low));
    assertEquals(0, allHighs.indexOf(high));
    assertEquals(3, allHighs.lastIndexOf(high));
    assertEquals(-1, allHighs.indexOf(low));
    assertEquals(-1, allHighs.lastIndexOf(low));
  }

}
