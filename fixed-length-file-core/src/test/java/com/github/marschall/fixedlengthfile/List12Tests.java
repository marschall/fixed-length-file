package com.github.marschall.fixedlengthfile;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.openjdk.jol.info.ClassLayout;

class List12Tests {

  @Test
  void addAndSize() {
    List<String> list = new List12<>();
    assertTrue(list.isEmpty());
    assertEquals(0, list.size());

    assertFalse(list.contains("first"));
    assertFalse(list.contains("second"));
    assertFalse(list.contains("third"));
    assertFalse(list.containsAll(List.of("first", "second")));
    assertFalse(list.containsAll(List.of("first", "second", "third")));
    assertEquals(-1, list.indexOf("first"));
    assertEquals(-1, list.lastIndexOf("first"));
    assertEquals(-1, list.indexOf("second"));
    assertEquals(-1, list.lastIndexOf("second"));
    assertEquals(-1, list.indexOf("third"));
    assertEquals(-1, list.lastIndexOf("third"));

    assertTrue(list.add("first"));
    assertFalse(list.isEmpty());
    assertEquals(1, list.size());

    assertTrue(list.contains("first"));
    assertFalse(list.contains("second"));
    assertFalse(list.contains("third"));
    assertFalse(list.containsAll(List.of("first", "second")));
    assertThrows(NullPointerException.class, () -> list.containsAll(Arrays.asList("first", null)));
    assertFalse(list.containsAll(List.of("first", "second", "third")));
    assertEquals(0, list.indexOf("first"));
    assertEquals(0, list.lastIndexOf("first"));
    assertEquals(-1, list.indexOf("second"));
    assertEquals(-1, list.lastIndexOf("second"));
    assertEquals(-1, list.indexOf("third"));
    assertEquals(-1, list.lastIndexOf("third"));

    assertTrue(list.add("second"));
    assertFalse(list.isEmpty());
    assertEquals(2, list.size());

    assertTrue(list.contains("first"));
    assertTrue(list.contains("second"));
    assertFalse(list.contains("third"));
    assertTrue(list.containsAll(List.of("first", "second")));
    assertFalse(list.containsAll(List.of("first", "second", "third")));
    assertEquals(0, list.indexOf("first"));
    assertEquals(0, list.lastIndexOf("first"));
    assertEquals(1, list.indexOf("second"));
    assertEquals(1, list.lastIndexOf("second"));
    assertEquals(-1, list.indexOf("third"));
    assertEquals(-1, list.lastIndexOf("third"));

    assertThrows(RuntimeException.class, () -> list.add("third"));
  }

  @Test
  void contains() {
    List<String> list = new List12<>();
    assertFalse(list.contains("first"));

    assertTrue(list.add("first"));
    assertTrue(list.contains("first"));
    assertFalse(list.contains("second"));

    assertTrue(list.add("second"));
    assertTrue(list.contains("first"));
    assertTrue(list.contains("second"));
    assertFalse(list.contains("third"));
    assertThrows(NullPointerException.class, () -> list.contains(null));
  }

  @Test
  void containsAll() {
    List<String> list = new List12<>();
    assertThrows(NullPointerException.class, () -> list.containsAll(null));
    assertTrue(list.containsAll(List.of()));
    assertFalse(list.containsAll(List.of("first")));

    assertTrue(list.add("first"));
    assertTrue(list.containsAll(List.of("first")));
    assertTrue(list.containsAll(List.of("first", "first")));
    assertThrows(NullPointerException.class, () -> list.containsAll(Arrays.asList("first", null)));


    assertTrue(list.add("second"));
    assertTrue(list.containsAll(List.of("second", "first")));
  }

  @Test
  void indexOfThrowsOnNull() {
    List<String> list = new List12<>();
    assertThrows(NullPointerException.class, () -> list.indexOf(null));
    assertThrows(NullPointerException.class, () -> list.lastIndexOf(null));
  }

  @Test
  void forEach() {
    List<String> accumulator = new ArrayList<>(2);
    List<String> list = new List12<>();
    list.forEach(accumulator::add);
    assertTrue(accumulator.isEmpty());

    assertTrue(list.add("first"));
    list.forEach(accumulator::add);
    assertEquals(List.of("first"), accumulator);

    accumulator.clear();
    assertTrue(list.add("second"));
    list.forEach(accumulator::add);
    assertEquals(List.of("first", "second"), accumulator);
  }

  @Test
  void addAll() {
    List<String> list = new List12<>();
    assertFalse(list.addAll(List.of()));
    assertTrue(list.isEmpty());
    assertTrue(list.addAll(List.of("first", "second")));
    assertEquals(list, List.of("first", "second"));
  }

  @Test
  void addAllIndex() {
    List<String> list = new List12<>();
    assertThrows(RuntimeException.class, () -> list.addAll(2, List.of("end")));
    assertFalse(list.addAll(0, List.of()));
    assertFalse(list.addAll(1, List.of()));
    assertTrue(list.isEmpty());
    assertTrue(list.addAll(0, List.of("first", "second")));
    assertEquals(list, List.of("first", "second"));
    assertFalse(list.addAll(1, List.of()));

    assertEquals("second", list.remove(1));
    assertTrue(list.addAll(1, List.of("third")));
    assertEquals(list, List.of("first", "third"));

    assertThrows(RuntimeException.class, () -> list.addAll(0, List.of("fourth")));
    assertThrows(RuntimeException.class, () -> list.addAll(1, List.of("fourth")));
  }

  @Test
  void addIndex() {
    List<String> list = new List12<>();
    List<String> arrayList = new ArrayList<>();
    assertThrows(IndexOutOfBoundsException.class, () -> list.add(1, "first"));
    assertThrows(IndexOutOfBoundsException.class, () -> arrayList.add(1, "first"));

    list.add(0, "second");
    arrayList.add(0, "second");
    list.add(0, "first");
    arrayList.add(0, "first");

    assertEquals(arrayList, list);

    list.remove(1);
    arrayList.remove(1);
    list.add(1, "third");
    arrayList.add(1, "third");

    assertEquals(arrayList, list);
  }

  @Test
  void clear() {
    List<String> list = new List12<>();
    list.addAll(List.of("first", "second"));
    list.clear();
    assertTrue(list.isEmpty());
  }

  @Test
  void duplicates() {
    List<String> list = new List12<>();
    assertTrue(list.containsAll(List.of()));

    assertTrue(list.add("first"));
    assertTrue(list.containsAll(List.of("first", "first")));
    assertThrows(NullPointerException.class, () -> list.containsAll(Arrays.asList("first", null)));
    assertTrue(list.add("first"));
    assertTrue(list.containsAll(List.of("first", "first")));

    assertEquals(0, list.indexOf("first"));
    assertEquals(1, list.lastIndexOf("first"));
  }

  @Test
  void testToString() {
    List<String> list = new List12<>();
    assertEquals(List.of().toString(), list.toString());
    list.add("first");
    assertEquals(List.of("first").toString(), list.toString());
    list.add("second");
    assertEquals(List.of("first", "second").toString(), list.toString());
  }

  @Test
  void testHashCode() {
    List<String> list = new List12<>();
    assertEquals(List.of().hashCode(), list.hashCode(), "hashCode");
    list.add("first");
    assertEquals(List.of("first").hashCode(), list.hashCode(), "hashCode");
    list.add("second");
    assertEquals(List.of("first", "second").hashCode(), list.hashCode(), "hashCode");
  }

  @Test
  void testEquals() {
    List<String> list = new List12<>();
    assertEquals(list, list);
    assertEquals(list, List.of());
    assertNotEquals(list, List.of("first"));
    assertNotEquals(list, List.of("first", "second"));

    assertTrue(list.add("first"));
    assertEquals(list, List.of("first"));
    assertNotEquals(list, List.of("second"));
    assertNotEquals(list, List.of("first", "second"));
    assertNotEquals(list, Set.of("first", "second"));

    list.add("second");
    assertEquals(list, List.of("first", "second"));
    assertNotEquals(list, List.of("first"));
    assertNotEquals(list, List.of("first", "first"));
    assertNotEquals(list, List.of("second", "second"));
    assertEquals(List.of("first", "second"), list);
  }
  
  @Test
  void get() {
    List<String> list = new List12<>();
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(2));

    assertTrue(list.add("first"));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    assertEquals("first", list.get(0));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(2));

    assertTrue(list.add("second"));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    assertEquals("first", list.get(0));
    assertEquals("second", list.get(1));
    assertThrows(IndexOutOfBoundsException.class, () -> list.get(2));
  }

  @Test
  void set() {
    List<String> list = new List12<>();
    assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, "first"));
    assertThrows(IndexOutOfBoundsException.class, () -> list.set(0, "first"));
    assertThrows(IndexOutOfBoundsException.class, () -> list.set(1, "second"));
    assertThrows(IndexOutOfBoundsException.class, () -> list.set(2, "third"));


    assertTrue(list.addAll(List.of("first", "second")));
    assertEquals("first", list.set(0, "1"));
    assertEquals("second", list.set(1, "2"));

    assertEquals(List.of("1", "2"), list);
  }

  @Test
  void toArray() {
    List<String> list = new List12<>();
    assertArrayEquals(new Object[0], list.toArray());

    assertTrue(list.add("first"));
    assertArrayEquals(new Object[] {"first"}, list.toArray());

    assertTrue(list.add("second"));
    assertArrayEquals(new Object[] {"first", "second"}, list.toArray());
  }

  @Test
  void toArrayWithArray() {
    List<String> list = new List12<>();
    assertTrue(list.addAll(List.of("first", "second")));
    String[] input = new String[2];
    String[] output = list.toArray(input);
    assertSame(input, output);
    assertArrayEquals(new String[] {"first", "second"}, output);

    input = new String[3];
    input[2] = "third";
    output = list.toArray(input);
    assertSame(input, output);
    assertArrayEquals(new String[] {"first", "second", null}, output);
  }

  @Test
  void remove() {
    List<String> list = new List12<>();
    assertThrows(NullPointerException.class, () -> list.remove(null));
    assertTrue(list.addAll(List.of("first", "second")));

    assertFalse(list.remove("third"));

    assertTrue(list.remove("first"));
    assertEquals(list, List.of("second"));

    assertTrue(list.add("third"));
    assertEquals(list, List.of("second", "third"));

    assertTrue(list.remove("third"));
    assertEquals(list, List.of("second"));

    assertTrue(list.remove("second"));
    assertTrue(list.isEmpty());
  }

  @Test
  void removeIndex() {
    List<String> list = new List12<>();
    assertThrows(NullPointerException.class, () -> list.remove(null));
    assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1));
    assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
    assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1));
    assertTrue(list.addAll(List.of("first", "second")));

    assertThrows(IndexOutOfBoundsException.class, () -> list.remove(2));

    assertEquals("second", list.remove(1));
    assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1));
    assertEquals(List.of("first"), list);
    
    assertEquals("first", list.remove(0));
    assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1));
    assertTrue(list.isEmpty());
  }

  @Test
  void removeAll() {
    List<String> list = new List12<>();
    assertTrue(list.addAll(List.of("first", "second")));
    assertThrows(NullPointerException.class, () -> list.removeAll(null));
    //assertThrows(NullPointerException.class, () -> list.removeAll(Arrays.asList(null, "first")));

    assertFalse(list.removeAll(List.of("third")));
    assertFalse(list.removeAll(List.of()));
    assertEquals(List.of("first", "second"), list);

    assertTrue(list.removeAll(List.of("third", "second")));
    assertEquals(List.of("first"), list);

    assertTrue(list.add("second"));
    assertTrue(list.removeAll(List.of("first", "second", "third")));
    assertTrue(list.isEmpty());
  }

  @Test
  void removeAllDuplicates() {
    List<String> list = new List12<>();
    assertTrue(list.addAll(List.of("first", "first")));

    assertTrue(list.removeAll(List.of("first")));
    assertTrue(list.isEmpty());
  }

  @Test
  void removeAllRegression() {
    List<String> list = new List12<>();
    assertTrue(list.addAll(List.of("first", "second")));

    assertTrue(list.removeAll(List.of("first")));
    assertEquals(List.of("second"), list);
  }

  @Test
  void removeFirst() {
    List<String> list = new List12<>();
    assertTrue(list.addAll(List.of("first", "second")));
    assertEquals("first", list.removeFirst());
    assertEquals(List.of("second"), list);
    assertEquals("second", list.removeFirst());
    assertTrue(list.isEmpty());
  }

  @Test
  void removeLast() {
    List<String> list = new List12<>();
    assertTrue(list.addAll(List.of("first", "second")));
    assertEquals("second", list.removeLast());
    assertEquals(List.of("first"), list);
    assertEquals("first", list.removeLast());
    assertTrue(list.isEmpty());
  }

  @Test
  void retainAll() {
    List<String> list = new List12<>();
    assertFalse(list.retainAll(List.of()));
    
    assertTrue(list.addAll(List.of("first", "second")));
    assertThrows(NullPointerException.class, () -> list.retainAll(null));

    assertFalse(list.retainAll(Set.of("first", "second", "third", "fourth")));
    assertEquals(List.of("first", "second"), list);

    assertTrue(list.retainAll(Set.of("first", "third", "fourth")));
    assertEquals(List.of("first"), list);

    assertTrue(list.retainAll(Set.of("third", "fourth")));
    assertTrue(list.isEmpty());

    assertTrue(list.addAll(List.of("first", "second")));
    assertTrue(list.retainAll(List.of()));
    assertTrue(list.isEmpty());
  }

  @Test
  void retainAllRegression() {
    List<String> list = new List12<>();
    assertTrue(list.addAll(List.of("first", "second")));

    assertTrue(list.retainAll(Set.of("first")));
    assertEquals(List.of("first"), list);
    
    list.clear();
    assertTrue(list.addAll(List.of("first", "second")));

    assertTrue(list.retainAll(Set.of("second")));
    assertEquals(List.of("second"), list);
  }

  @Test
  void sortNoComparator() {
    List<Integer> list = new List12<>();

    list.sort(null);
    assertTrue(list.isEmpty());
    
    list.add(2);
    list.sort(null);
    assertEquals(List.of(2), list);
    
    list.add(1);
    list.sort(null);
    assertEquals(List.of(1, 2), list);
    
    list.clear();
    assertTrue(list.addAll(List.of(1, 2)));
    list.sort(null);
    assertEquals(List.of(1, 2), list);
  }

  @Test
  void sortWithComparator() {
    Comparator<Integer> comparator = Integer::compareUnsigned;
    List<Integer> list = new List12<>();

    list.sort(comparator);
    assertTrue(list.isEmpty());
    
    list.add(-1);
    list.sort(comparator);
    assertEquals(List.of(-1), list);
    
    list.add(Integer.MIN_VALUE);
    list.sort(comparator);
    assertEquals(List.of(Integer.MIN_VALUE, -1), list);
    
    list.clear();
    assertTrue(list.addAll(List.of(Integer.MIN_VALUE, -1)));
    list.sort(comparator);
    assertEquals(List.of(Integer.MIN_VALUE, -1), list);
  }

  @Disabled
  @Test
  void layout() {
    List<Integer> list12 = new List12<>();
    List<Integer> arrayList = new ArrayList<>();
    list12.addAll(List.of(1, 2));
    arrayList.addAll(List.of(1, 2));
    ClassLayout layout = ClassLayout.parseInstance(list12);
    System.out.println(layout.toPrintable());
    layout = ClassLayout.parseInstance(arrayList);
    System.out.println(layout.toPrintable());
  }

}
