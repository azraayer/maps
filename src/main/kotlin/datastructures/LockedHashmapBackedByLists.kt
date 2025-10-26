package datastructures

import java.util.concurrent.locks.ReentrantLock

class LockedHashmapBackedByLists<K,V> : LockedMap<K,V>(lock = ReentrantLock(), target = HashmapBackedByLists<K,V>()) {
}