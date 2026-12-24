package com.github.marschall.fixedlengthfile;

import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;

/**
 * A mutable list that can contain up to 2 not-{@code null} elements.
 * <p>
 * This list is not thread-safe.
 * 
 * @implNote
 * {@link #size()} is computed dynamically but should be fast.
 * 
 * @param <E> the element type
 * @see List#of(Object, Object)
 */
public final class List12<E> implements List<E>, RandomAccess {

  // ArrayList#addAll calls #toArray() so we make this case allocation free
  private static final Object[] EMPTY_ARRAY = new Object[0];
  private E first;
  private E second;

  @Override
  public E get(int index) {
    return switch (index) {
      case 0 -> {
        if (this.first != null) {
          yield this.first;
        } else {
          throw new IndexOutOfBoundsException(index);
        }
      }
      case 1 -> {
        if (this.second != null) {
          yield this.second;
        } else {
          throw new IndexOutOfBoundsException(index);
        }
      }
      default -> throw new IndexOutOfBoundsException(index);
    };
  }

  @Override
  public E set(int index, E element) {
    Objects.requireNonNull(element);
    return switch (index) {
      case 0 -> {
        if (this.first != null) {
          E previous = this.first;
          this.first = element;
          yield previous;
        } else {
          throw new IndexOutOfBoundsException(index);
        }
      }
      case 1 -> {
        if (this.second != null) {
          E previous = this.second;
          this.second = element;
          yield previous;
        } else {
          throw new IndexOutOfBoundsException(index);
        }
      }
      default -> throw new IndexOutOfBoundsException(index);
    };
  }

  @Override
  public void clear() {
    this.first = null;
    this.second = null;
  }

  @Override
  public boolean contains(Object o) {
    Objects.requireNonNull(o);
    return this.first != null && this.first.equals(o)
        || this.second != null && this.second.equals(o);
  }

  @Override
  public boolean containsAll(Collection<?> c) {
    for (Object o : c) {
      if (!this.contains(o)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int indexOf(Object o) {
    Objects.requireNonNull(o);
    if (this.first != null && this.first.equals(o)) {
      return 0;
    }
    if (this.second != null && this.second.equals(o)) {
      return 1;
    }
    return -1;
  }

  @Override
  public int lastIndexOf(Object o) {
    Objects.requireNonNull(o);
    if (this.second != null && this.second.equals(o)) {
      return 1;
    }
    if (this.first != null && this.first.equals(o)) {
      return 0;
    }
    return -1;
  }

  @Override
  public void forEach(Consumer<? super E> action) {
    if (this.first != null) {
      action.accept(this.first);
    }
    if (this.second != null) {
      action.accept(this.second);
    }
  }

  @Override
  public Iterator<E> iterator() {
    return new List12Iterator();
  }

  @Override
  public ListIterator<E> listIterator() {
    return new List12Iterator();
  }

  @Override
  public ListIterator<E> listIterator(int index) {
    Objects.checkIndex(index, this.size());
    return new List12Iterator(index);
  }

  @Override
  public List<E> subList(int fromIndex, int toIndex) {
    // TODO empty, same size
    Objects.checkFromToIndex(fromIndex, toIndex, this.size());
    return new SubList(fromIndex, toIndex);
  }
  
  @SuppressWarnings({ "rawtypes", "unchecked" })
  @Override
  public void sort(Comparator<? super E> c) {
    // only sort if we have two elements
    if (this.second != null) {
      if (c != null) {
        if (c.compare(this.first, this.second) > 0) {
          this.swap();
        }
      } else {
        if (((Comparable) this.first).compareTo(this.second) > 0) {
          swap();
        }
      }
    }
  }

  private void swap() {
    E temp = this.first;
    this.first = this.second;
    this.second = temp;
  }

  @Override
  public boolean add(E e) {
    Objects.requireNonNull(e);
    if (this.first == null) {
      this.first = e;
      return true;
    }
    if (this.second == null) {
      this.second = e;
      return true;
    }
    throw new IllegalStateException("list capacity is reached");
  }

  @Override
  public boolean addAll(Collection<? extends E> c) {
    if (c.isEmpty()) {
      return false;
    }
    for (E e : c) {
      this.add(e);
    }
    return true;
  }

  @Override
  public void add(int index, E element) {
    Objects.requireNonNull(element);
    if (this.second != null) {
      throw new IllegalStateException("list capacity is reached");
    }
    switch (index) {
      case 0 -> {
        this.second = this.first;
        this.first = element;
      }
      case 1 -> {
        if (this.first != null) {
          this.second = element;
        } else {
          throw new IndexOutOfBoundsException(index);
        }
      }
      default -> throw new IndexOutOfBoundsException(index);
    };
  }

  @Override
  public boolean addAll(int index, Collection<? extends E> c) {
    if (c.isEmpty()) {
      return false;
    }
    int i = index;
    for (E e : c) {
      this.add(i++, e);
    }
    return true;
  }

  @Override
  public boolean remove(Object o) {
    Objects.requireNonNull(o);
    if (this.first != null && this.first.equals(o)) {
      this.first = this.second;
      this.second = null;
      return true;
    }
    if (this.second != null && this.second.equals(o)) {
      this.second = null;
      return true;
    }
    return false;
  }

  /**
   * {@inheritDoc}
   * 
   * @implNote
   * Does not iterate over {@code c}, assumes {@code Collection#contains(Object)} is fast.
   */
  @Override
  public boolean removeAll(Collection<?> c) {
    if (c.isEmpty()) {
      return false;
    }
    boolean changed = false;
    if (this.second != null && c.contains(this.second)) {
      this.second = null;
      changed = true;
    }
    if (this.first != null && c.contains(this.first)) {
      this.first = this.second;
      this.second = null;
      changed = true;
    }
    return changed;
  }

  /**
   * {@inheritDoc}
   * 
   * @implNote
   * Does not iterate over {@code c}, assumes {@code Collection#contains(Object)} is fast.
   */
  @Override
  public boolean retainAll(Collection<?> c) {
    boolean changed = false;
    if (c.isEmpty()) {
      changed = this.first != null | this.second != null;
      this.first = null;
      this.second = null;
      return changed;
    }

    if (this.second != null && !c.contains(this.second)) {
      this.second = null;
      changed = true;
    }
    if (this.first != null && !c.contains(this.first)) {
      this.first = this.second;
      this.second = null;
      changed = true;
    }

    return changed;
  }

  @Override
  public E remove(int index) {
    return switch (index) {
      case 0 -> {
        if (this.first != null) {
          E previous = this.first;
          this.first = this.second;
          this.second = null;
          yield previous;
        } else {
          throw new IndexOutOfBoundsException(index);
        }
      }
      case 1 -> {
        if (this.second != null) {
          E previous = this.second;
          this.second = null;
          yield previous;
        } else {
          throw new IndexOutOfBoundsException(index);
        }
      }
      default -> throw new IndexOutOfBoundsException(index);
    };
  }

  @Override
  public E removeFirst() {
    if (this.first !=  null) {
      E first = this.first;
      this.first = this.second;
      this.second = null;
      return first;
    } else {
      throw new NoSuchElementException();
    }
  }

  @Override
  public E removeLast() {
    if (this.second != null) {
      E last = this.second;
      this.second = null;
      return last;
    }
    if (this.first != null) {
      E last = this.first;
      // we already know second is null
      this.first = null;
      return last;
    }
    throw new NoSuchElementException();
  }
  
  @Override
  public void replaceAll(UnaryOperator<E> operator) {
    Objects.requireNonNull(operator);
    if (this.first != null) {
      this.first = Objects.requireNonNull(operator.apply(this.first));
    }
    if (this.second != null) {
      this.second = Objects.requireNonNull(operator.apply(this.second));
    }
  }

  @Override
  public boolean isEmpty() {
    return this.first == null;
  }

  @Override
  public int size() {
    if (this.first == null) {
      return 0;
    }
    return this.second == null ? 1 : 2;
  }

  @Override
  public Object[] toArray() {
    return switch (this.size()) {
      case 0 -> EMPTY_ARRAY;
      case 1 -> new Object[] {this.first};
      case 2 -> new Object[] {this.first, this.second};
      default -> throw new AssertionError("unexpected size");
    };
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> T[] toArray(IntFunction<T[]> generator) {
    T[] array = generator.apply(this.size());
    if (this.first != null) {
      array[0] = (T) this.first;
    }
    if (this.second != null) {
      array[1] = (T) this.second;
    }
    return array;
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> T[] toArray(T[] input) {
    T[] output = input.length >= this.size() ? input : (T[]) Array.newInstance(input.getClass().getComponentType(), this.size());
    int i = 0;
    if (this.first != null) {
      output[0] = (T) this.first;
      i += 1;
    }
    if (this.second != null) {
      output[1] = (T) this.second;
      i += 1;
    }
    if (output.length > this.size()) {
      output[i] = null;
    }
    return output;
  }

  @Override
  public String toString() {
    return switch (this.size()) {
      case 0 -> "[]";
      case 1 -> '[' + this.first.toString() + ']';
      case 2 -> '[' + this.first.toString() + ", " + this.second.toString() + ']';
      default -> throw new AssertionError("unexpected size");
    };
  }

  @Override
  public int hashCode() {
    return switch (this.size()) {
      case 0 -> 1;
      case 1 -> 31 + this.first.hashCode();
      case 2 -> (31 + this.first.hashCode()) * 31 + this.second.hashCode();
      default -> throw new AssertionError("unexpected size");
    };
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) {
      return true;
    }
    if (!(obj instanceof List other)) {
      return false;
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

  private final class List12Iterator implements ListIterator<E> {

    private int index;

    List12Iterator() {
      this(0);
    }

    List12Iterator(int index) {
      this.index = index;
    }

    @Override
    public boolean hasNext() {
      return this.index < List12.this.size();
    }

    @Override
    public E next() {
      if (!this.hasNext()) {
        throw new NoSuchElementException();
      }
      E next = List12.this.get(this.index);
      this.index += 1;
      return next;
    }

    @Override
    public boolean hasPrevious() {
      return this.index > 0;
    }

    @Override
    public E previous() {
      if (!this.hasPrevious()) {
        throw new NoSuchElementException();
      }
      this.index -= 1;
      return List12.this.get(this.index);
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
      // TODO Auto-generated method stub
    }

    @Override
    public void set(E e) {
      // TODO Auto-generated method stub
    }

    @Override
    public void add(E e) {
      // TODO Auto-generated method stub
    }

  }

  private final class SubList extends AbstractList<E> implements RandomAccess {
    // barely optimized
    // TODO clear, remove, ...

    // both values can only be between 0 and 1, could be packed into two bits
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
    public E get(int index) {
      Objects.checkIndex(index, this.size());
      return List12.this.get(index + (int) this.fromIndex);
    }

  }

}
