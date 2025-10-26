package datastructures

import java.util.concurrent.locks.Lock
import kotlin.concurrent.withLock

abstract class LockedMap<K,V>(
    private val lock: Lock,
    private val target: CustomMutableMap<K,V>
) : CustomMutableMap<K,V> {

    override fun get(key: K): V? = lock.withLock { target.get(key) }
    override fun remove(key: K): V? = lock.withLock { target.remove(key) }
    override fun put(key: K, value: V): V? = lock.withLock { target.put(key,value) }

    override fun iterator(): Iterator<CustomMutableMap.Entry<K, V>> {
        val entries = CustomLinkedList<CustomMutableMap.Entry<K,V>>()
        lock.withLock {
            for(entry in target){
                entries.addFirst(entry)
            }
            return entries.iterator()
        }
    }
}