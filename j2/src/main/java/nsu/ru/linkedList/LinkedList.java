package nsu.ru.linkedList;

import nsu.ru.node.Node;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class LinkedList implements Iterable<String> {
    private Node head;

    public LinkedList() {
        this.head = null;
    }

    synchronized public void addFirst(String data) {
        Node newNode = new Node(data, null, this.head);
        if (this.head != null) {
            this.head.setPrev(newNode);
        }
        this.head = newNode;
    }

    synchronized public Node getHead() {
        return head;
    }

    synchronized public void setHead(Node head) {
        this.head = head;
    }

    @Override
    public Iterator<String> iterator() {
        final List<String> snapshot = new ArrayList<>();
        synchronized (this) {
            Node current = head;
            while (current != null) {
                snapshot.add(current.getData());
                current = current.getNext();
            }
        }

        return new Iterator<>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < snapshot.size();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return snapshot.get(currentIndex++);
            }
        };
    }
}