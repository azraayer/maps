package datastructures

import java.util.concurrent.locks.Lock
import java.util.concurrent.locks.ReentrantLock

class LockedListBasedMap<K,V> : LockedMap<K,V>(lock = ReentrantLock(), target = ListBasedMap<K,V>()) {

}