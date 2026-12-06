
// each node holds one item and points to the next node in line
class Node<T> {
    T data;
    Node<T> next;

    Node(T data) {
        this.data = data;
        this.next = null;
    }
}

public class QueueLinkedList<T> {
    private Node<T> front;
    private Node<T> rear;

    // Constructor
    public QueueLinkedList() {
        front = null;
        rear = null;
    }

    // add element at rear
    public void add(T item) {
        Node<T> newNode = new Node<>(item);
        if (rear == null) {           // if empty
            front = rear = newNode;
        } else {
            rear.next = newNode;      // link new node
            rear = newNode;           // move rear to new node
        }
    }

    // remove from front
    public T remove() {
        if (isEmpty()) {
            System.out.println("Queue is empty!");
            return null;
        }
        T item = front.data;
        front = front.next;

        //if queue becomes empty
        if (front == null) {
            rear = null;
        }
        return item;
    }
    // get front element
    public T peek() {
        if (isEmpty()) {
            System.out.println("Queue is empty!");
            return null;
        }
        return front.data;
    }

    // check if empty
    public boolean isEmpty() {
        return front == null;
    }
}
