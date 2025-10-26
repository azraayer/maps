package datastructures; //bole baslar

import org.jetbrains.annotations.Nullable;

import java.util.Iterator;

public class ListBasedMap<K,V> implements CustomMutableMap<K,V> {

    private final CustomLinkedList<CustomMutableMap.Entry<K,V>> contents = new CustomLinkedList<>();

    @Override
    public Iterator<Entry<K,V>> iterator(){
        return contents.iterator();
    }

    @Override
    public @Nullable V get(K key){
        for(Entry<K,V> entry : contents){
            if (entry.getKey().equals(key)){
                return entry.getValue();
            }
        }
        return null;
    }


    @Override
    public @Nullable V put(K key, V value){
        final @Nullable V prev = get(key);
        remove(key);
        contents.addFirst( new CustomMutableMap.Entry(key, value));
        return prev;
    }

    @Override
    public @Nullable V remove(K key){
        final Iterator<CustomMutableMap.Entry<K,V>> iterator = contents.iterator();
        while(iterator.hasNext()){
            final Entry<K,V> entry = iterator.next();
            if (entry.getKey().equals(key)){
                iterator.remove();
                return entry.getValue();
            }
        }
        return null;
    }
}

