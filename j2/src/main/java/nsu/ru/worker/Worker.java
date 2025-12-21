package nsu.ru.worker;

import nsu.ru.linkedList.LinkedList;
import nsu.ru.node.Node;

public class Worker extends Thread {
    private final LinkedList list;
    private final long delay;
    private final long passDelay;

    public Worker(LinkedList list, long delay, long passDelay) {
        this.list = list;
        this.delay = delay;
        this.passDelay = passDelay;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                bubbleSortPass();
                Thread.sleep(passDelay);
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }

    private void bubbleSortPass() throws InterruptedException {
        Node current = list.getHead();
        if (current == null) {
            return;
        }

        while (current != null && current.getNext() != null) {
            Node first = current;
            Node second = current.getNext();

            synchronized (first) {
                synchronized (second) {
                    if (first.getNext() == second && second.getPrev() == first) {
                        if (first.getData().compareTo(second.getData()) > 0) {
                            swapNodes(first, second);
                            current = second;
                        }
                    }
                }
            }

            Thread.sleep(delay);
            current = current.getNext();
        }
    }

    private void swapNodes(Node node1, Node node2) {
        Node prev1 = node1.getPrev();
        Node next2 = node2.getNext();

        if (prev1 != null) {
            prev1.setNext(node2);
        }
        node2.setPrev(prev1);
        node2.setNext(node1);
        node1.setPrev(node2);
        node1.setNext(next2);
        if (next2 != null) {
            next2.setPrev(node1);
        }

        if (list.getHead() == node1) {
            list.setHead(node2);
        }
    }
}