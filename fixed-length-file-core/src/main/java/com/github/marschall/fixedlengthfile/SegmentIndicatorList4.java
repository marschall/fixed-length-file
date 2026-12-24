package com.github.marschall.fixedlengthfile;

import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * An immutable {@link List} containing exactly four {@link SegmentIndicator}s.
 * 
 * @implNote
 * We store four ordinals in a single {@code byte} and nothing else
 */
public final class SegmentIndicatorList4 implements List<SegmentIndicator>, RandomAccess {

  // Enum#values clones the array so we have a constant here
  private static final SegmentIndicator[] SEGMENT_INDICATORS = SegmentIndicator.values();

  private static final int SIZE = 4;
  private final byte elements;

  private SegmentIndicatorList4(byte elements) {
    this.elements = elements;
  }

  public static List<SegmentIndicator> of(SegmentIndicator first, SegmentIndicator second, SegmentIndicator third,
      SegmentIndicator fourth) {
    int elements = fourth.ordinal() << 6
        | third.ordinal() << 4
        | second.ordinal() << 2
        | first.ordinal();
    return new SegmentIndicatorList4((byte) elements);
  }

  @Override
  public SegmentIndicator get(int index) {
    Objects.checkIndex(index, this.size());
    int ordinal = ordinalAt(index);
    return SEGMENT_INDICATORS[ordinal];
  }

  @Override
  public int size() {
    return SIZE;
  }

  @Override
  public boolean isEmpty() {
    return false;
  }


  /**
   * {@inheritDoc}
   * 
   * @implNote
   * Runs branch free (except for the type check) in constant time.
   */
  @Override
  public int indexOf(Object o) {
    if (!(o instanceof SegmentIndicator segmentIndicator)) {
      return -1;
    }
    int matches = matches(segmentIndicator);
    int lowest = matches & -matches;
    return (31 - Integer.numberOfLeadingZeros(lowest)) >> 1;
  }

  /**
   * {@inheritDoc}
   * 
   * @implNote
   * Runs branch free (except for the type check) in constant time.
   */
  @Override
  public boolean contains(Object o) {
    if (!(o instanceof SegmentIndicator segmentIndicator)) {
      return false;
    }
    return matches(segmentIndicator) != 0;
  }

  @Override
  public boolean containsAll(Collection<?> c) {
    for (Object each : c) {
      if (!this.contains(each)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public boolean retainAll(Collection<?> c) {
    throw new UnsupportedOperationException();
  }

  /**
   * {@inheritDoc}
   * 
   * @implNote
   * Runs branch free (except for the type check) in constant time.
   */
  @Override
  public int lastIndexOf(Object o) {
    if (!(o instanceof SegmentIndicator segmentIndicator)) {
      return -1;
    }
    int matches = matches(segmentIndicator);
    return (31 - Integer.numberOfLeadingZeros(matches)) >> 1;
  }
  
  private int matches(SegmentIndicator segmentIndicator) {
    int ordinal = segmentIndicator.ordinal();
    // put the ordinal in all four possible positions oo oo oo oo
    int pattern = ordinal * 0b01_01_01_01;
    // xor with inverted values to find matches
    int found = this.elements ^ ~pattern;
    // an ordinal uses two bits, both have to match, so and them
    return (found & 0b10101010) & (found & 0b1010101) << 1;
  }

  private int ordinalAt(int i) {
    return (this.elements & 0b11 << (2 * i)) >>> (i * 2);
  }

  @Override
  public Iterator<SegmentIndicator> iterator() {
    return new SegmentIndicatorIterator();
  }

  @Override
  public ListIterator<SegmentIndicator> listIterator() {
    return new SegmentIndicatorIterator();
  }

  @Override
  public ListIterator<SegmentIndicator> listIterator(int index) {
    Objects.checkIndex(index, this.size());
    return new SegmentIndicatorIterator(index);
  }

  @Override
  public List<SegmentIndicator> subList(int fromIndex, int toIndex) {
    // TODO empty, same size
    Objects.checkFromToIndex(fromIndex, toIndex, this.size());
    return new SubList(fromIndex, toIndex);
  }

  @Override
  public boolean add(SegmentIndicator e) {
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean remove(Object o) {
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean addAll(Collection<? extends SegmentIndicator> c) {
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean addAll(int index, Collection<? extends SegmentIndicator> c) {
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean removeAll(Collection<?> c) {
    throw new UnsupportedOperationException();
  }

  @Override
  public void clear() {
    throw new UnsupportedOperationException();
  }

  @Override
  public SegmentIndicator set(int index, SegmentIndicator element) {
    throw new UnsupportedOperationException();
  }

  @Override
  public void add(int index, SegmentIndicator element) {
    throw new UnsupportedOperationException();
  }

  @Override
  public void replaceAll(UnaryOperator<SegmentIndicator> operator) {
    throw new UnsupportedOperationException();
  }

  @Override
  public SegmentIndicator remove(int index) {
    throw new UnsupportedOperationException();
  }

  @Override
  public SegmentIndicator removeFirst() {
    throw new UnsupportedOperationException();
  }

  @Override
  public SegmentIndicator removeLast() {
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean removeIf(Predicate<? super SegmentIndicator> filter) {
    throw new UnsupportedOperationException();
  }

  @Override
  public int hashCode() {
    return (((31 + this.get(0).hashCode()) * 31
        + this.get(1).hashCode()) * 31
        + this.get(2).hashCode()) * 31
        + this.get(3).hashCode();
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) {
      return true;
    }
    if (!(obj instanceof List<?> other)) {
      return false;
    }
    if (other instanceof SegmentIndicatorList4 otherSegmentList) {
      return this.elements == otherSegmentList.elements;
    }
    if (this.size() != other.size()) {
      return false;
    }
    for (int i = 0; i < this.size(); i++) {
      if (this.get(i) != other.get(i)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public Object[] toArray() {
    return new Object[] {this.get(0), this.get(1), this.get(2), this.get(3)};
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> T[] toArray(IntFunction<T[]> generator) {
    T[] array = generator.apply(this.size());
    array[0] = (T) this.get(0);
    array[1] = (T) this.get(1);
    array[2] = (T) this.get(2);
    array[3] = (T) this.get(3);
    return array;
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> T[] toArray(T[] input) {
    T[] output = input.length >= this.size() ? input : (T[]) Array.newInstance(input.getClass().getComponentType(), this.size());
    for (int i = 0; i < this.size(); i++) {
      output[i] = (T) this.get(i);
    }
    if (output.length > this.size()) {
      output[this.size()] = null;
    }
    return output;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append('[');
    sb.append(this.get(0));
    sb.append(", ");
    sb.append(this.get(1));
    sb.append(", ");
    sb.append(this.get(2));
    sb.append(", ");
    sb.append(this.get(3));
    sb.append(']');
    return sb.toString();
  }

  private final class SegmentIndicatorIterator implements ListIterator<SegmentIndicator> {

    private int index;

    SegmentIndicatorIterator() {
      this(0);
    }

    SegmentIndicatorIterator(int index) {
      this.index = index;
    }

    @Override
    public boolean hasNext() {
      return this.index < SIZE;
    }

    @Override
    public SegmentIndicator next() {
      if (!this.hasNext()) {
        throw new NoSuchElementException();
      }
      SegmentIndicator indicator = SegmentIndicatorList4.this.get(this.index);
      this.index += 1;
      return indicator;
    }

    @Override
    public boolean hasPrevious() {
      return this.index > 0;
    }

    @Override
    public SegmentIndicator previous() {
      if (!this.hasPrevious()) {
        throw new NoSuchElementException();
      }
      this.index -= 1;
      return SegmentIndicatorList4.this.get(this.index);
    }

    @Override
    public int nextIndex() {
      return this.index;
    }

    @Override
    public int previousIndex() {
      return this.index - 1;
    }

    @Override
    public void remove() {
      throw new UnsupportedOperationException();
    }

    @Override
    public void set(SegmentIndicator e) {
      throw new UnsupportedOperationException();
    }

    @Override
    public void add(SegmentIndicator e) {
      throw new UnsupportedOperationException();
    }

  }

  private final class SubList extends AbstractList<SegmentIndicator> implements RandomAccess {
    // barely optimized

    // both values can only be between 0 and 3, could be packed into four bits
    private final short fromIndex;
    private final short toIndex;

    SubList(int fromIndex, int toIndex) {
      if (fromIndex > Short.MAX_VALUE) {
        throw new IllegalArgumentException();
      }
      if (toIndex > Short.MAX_VALUE) {
        throw new IllegalArgumentException();
      }
      this.fromIndex = (short) fromIndex;
      this.toIndex = (short) toIndex;
    }

    @Override
    public int size() {
      return (int) this.toIndex - (int) this.fromIndex;
    }

    @Override
    public SegmentIndicator get(int index) {
      Objects.checkIndex(index, this.size());
      return SegmentIndicatorList4.this.get(index + (int) this.fromIndex);
    }

  }

}
