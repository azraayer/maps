package datastructures

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.Lock
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private const val POW2_SIZE = true
private const val MAX_LOAD_FACTOR = 0.75
private const val DEFAULT_SIZE = 32

abstract class StripedGenericHashmap<K,V>(
    private val bucketFactory: BucketFactory<K,V>,
) : CustomMutableMap<K, V> {

    private val size: AtomicInteger = AtomicInteger(32)

    private var buckets: Array<CustomMutableMap<K, V>> = Array(DEFAULT_SIZE) { bucketFactory() }

    private val lockBuckets: Array<Lock> = Array (DEFAULT_SIZE) {ReentrantLock()}

    private fun resize(){
        try {
            lockBuckets.forEach { it.lock() }
            val entries = CustomLinkedList<CustomMutableMap.Entry<K, V>>()
            this.forEach(entries::addFirst)
            buckets = Array(buckets.size * 2) { bucketFactory() }
            entries.forEach { put(it.key, it.value) }
        } finally {
            lockBuckets.forEach { it.unlock() }
        }
    }

    final override fun put(key: K, value: V): V? {
        val lock = key.lockBucket()
        lock.lock()
        try {
            val result = key.bucket().put(key, value)
            if (result == null) {
                size.incrementAndGet()
                if (size.get() > buckets.size * MAX_LOAD_FACTOR) {
                    lock.unlock()
                    resize()
                    lock.lock()
                }
            }
            return result } finally {
                lock.unlock()
            }
    }

    private fun K.bucketIndex(): Int =
        if (POW2_SIZE) {
            hashCode() and (buckets.size - 1)
        } else {
            Math.floorMod(hashCode(), buckets.size)
        }

    private fun K.bucket(): CustomMutableMap<K, V> = buckets[bucketIndex()]

    private fun K.lockBucket(): Lock = lockBuckets[hashCode() and (DEFAULT_SIZE -1)]

    override fun iterator(): Iterator<CustomMutableMap.Entry<K, V>> {
        val entries = CustomLinkedList<CustomMutableMap.Entry<K,V>>()
        try {
            lockBuckets.forEach { it.lock() }
            for (bucket in buckets) {
                for (entry in bucket) {
                    entries.addFirst(entry)
                }
            }
            return entries.iterator()
        } finally {
            lockBuckets.forEach { it.unlock() }
        }
    }

    override fun get(key: K): V? {
        val lock = key.lockBucket()
        lock.lock()
        try {
            return key.bucket()[key]
        } finally {
            lock.unlock()
        }
    }

    override fun remove(key: K): V? {
        val lock = key.lockBucket()
        lock.withLock {
            val result = key.bucket().remove(key)
            if(result != null){
                size.decrementAndGet()
            }
            return result
        }
    }
}

class StripedHashmapBackedByLists<K, V> : StripedGenericHashmap<K,V>({ListBasedMap()})