import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class LRUCache<K, V> {
    private final int capacity;
    private final Map<K, Node<K, V>> map;
    private final DoublyLinkedList<K, V> dll;

    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock readLock = rwLock.readLock();
    private final Lock writeLock = rwLock.writeLock();

    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.map = new HashMap<>();
        this.dll = new DoublyLinkedList<>();
    }

    public synchronized V get(K key) {
        if (!map.containsKey(key)) return null;
        Node<K, V> node = map.get(key);
        dll.moveToFront(node);
        return node.value;
    }

//    public synchronized V get(K key) {
//        writeLock.lock();
//        try {
//            if (!map.containsKey(key)) return null;
//            Node<K, V> node = map.get(key);
//            dll.moveToFront(node);
//            return node.value;
//        } finally {
//            writeLock.unlock(); // Always unlock in finally block!
//        }
//    }

    public synchronized  void put(K key, V value) {
        if (map.containsKey(key)) {
            Node<K, V> node = map.get(key);
            node.value = value;
            dll.moveToFront(node);
        }  else {
            if (map.size() == capacity) {
                Node<K, V> lru = dll.removeLast();
                if (lru != null) map.remove(lru.key);
            }
            Node<K, V> newNode = new Node<>(key, value);
            dll.addFirst(newNode);
            map.put(key, newNode);
        }
    }

//    public synchronized  void put(K key, V value) {
//        writeLock.lock();
//        try {
//            if (map.containsKey(key)) {
//                Node<K, V> node = map.get(key);
//                node.value = value;
//                dll.moveToFront(node);
//            }  else {
//                if (map.size() == capacity) {
//                    Node<K, V> lru = dll.removeLast();
//                    if (lru != null) map.remove(lru.key);
//                }
//                Node<K, V> newNode = new Node<>(key, value);
//                dll.addFirst(newNode);
//                map.put(key, newNode);
//            }
//        }  finally {
//            writeLock.unlock();
//        }
//    }

    public synchronized void remove(K key) {
        if (!map.containsKey(key)) return;
        Node<K, V> node = map.get(key);
        dll.remove(node);
        map.remove(key);
    }
}
