package datastructures;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class CustomLinkedList<T> implements Iterable <T> {

    private interface Node<T> {
        ValueNode<T> getNext();

        void setNext(ValueNode<T> newNext);
    }

    private static class RootNode<T> implements Node<T> {
        private ValueNode<T> next = null;

        @Override
        public ValueNode<T> getNext() {
            return next;
        }

        @Override
        public void setNext(ValueNode<T> newNext) {
            next = newNext;
        }
    }

    private static class ValueNode<T> implements Node<T> {
        private final T value;
        private ValueNode<T> next;

        public ValueNode(T value, ValueNode<T> next) { //constructionda <> yok
            this.value = value;
            this.next = next;
        }

        public T getValue() {
            return value;
        }

        @Override
        public ValueNode<T> getNext() {
            return next;
        }

        @Override
        public void setNext(ValueNode<T> newNext) {
            next = newNext;
        }

    }

    private final RootNode<T> root = new RootNode<>();

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> prev = null;
            private Node<T> curr = root;
            private ValueNode<T> next = root.getNext();

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public T next() {
                final @Nullable ValueNode<T> nextNotNull = next;
                if (nextNotNull == null) {
                    throw new NoSuchElementException();
                }
                prev = curr;
                curr = nextNotNull;
                next = nextNotNull.getNext();
                return nextNotNull.getValue();
            }

            @Override
            public void remove() {
                if (prev == null) {
                    throw new IllegalStateException("Called remove before next!");
                }
                final Node<T> prevNotNull = prev;
                prevNotNull.setNext(next);
                curr = prevNotNull;
                prev = null;
            }
        };
    }

    public Boolean getIsEmpty() {
        return root.getNext() == null;
    }

    public void addFirst(T item) {
        root.setNext(new ValueNode<>(item, root.getNext()));
    }

    public @Nullable T removeFirst() {
        final ValueNode<T> toRemove = root.getNext();
        if (toRemove == null) {
            return null;
        }
        root.setNext(toRemove.getNext());
        return toRemove.getValue();
    }

    public @Nullable T peek() {
        if (root.getNext() != null) {
            return root.getNext().getValue();
        }
        return null;


    }
}
