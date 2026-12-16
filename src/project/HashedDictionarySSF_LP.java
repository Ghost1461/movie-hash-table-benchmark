package project;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class HashedDictionarySSF_LP<K, V> implements DictionaryInterface<K, V> {

    private static final int DEFAULT_CAPACITY = 5;
    private static final int MAX_CAPACITY = 1000000;
    private static final int MAX_SIZE = 2 * MAX_CAPACITY;




    private HashNode<K, V>[] hashTable;
    private int numberOfEntries;
    private int tableSize;
    private boolean integrityOK = false;
    private int collisionCount = 0;  // Çakışma sayısını tutacak sayaç
    private long totalIndexingTime = 0; // Toplam indeksleme süresini tutacak sayaç
    private long totalSearchTime = 0; // Tüm aramalarda geçen toplam süre
    private int searchCount = 0; // Yapılan toplam arama sayısı
    private double loadFactor;  // Kullanıcı tarafından ayarlanabilir yük faktörü

    public HashedDictionarySSF_LP(double loadFactor) {
        this(DEFAULT_CAPACITY, loadFactor); // Varsayılan yük faktörü 0.5
    }

    public HashedDictionarySSF_LP(int initialCapacity, double loadFactor) {
        initialCapacity = checkCapacity(initialCapacity);
        numberOfEntries = 0;

        tableSize = getNextPrime(initialCapacity);
        checkSize(tableSize);


        HashNode<K, V>[] temp = (HashNode<K, V>[]) new HashNode[tableSize];
        hashTable = temp;


        if (loadFactor > 0 && loadFactor <= 1) {
            this.loadFactor = loadFactor;
        } else {
            throw new IllegalArgumentException("Load factor must be > 0 and <= 1.");
        }

        integrityOK = true;
    }

    public void displayHashTable() {// Hash tablosunu display eder
        checkIntegrity();
        for (int index = 0; index < hashTable.length; index++) {
            if (hashTable[index] == null) {
                System.out.println(index + ": null");
            } else {
                System.out.println(index + ": " + hashTable[index].getKey() + " -> " + hashTable[index].getValue());
            }
        }
        System.out.println();
    }

    public void setLoadFactor(double newLoadFactor) {////Dinamik load factor ayarlar
        if (newLoadFactor > 0 && newLoadFactor <= 1) {
            this.loadFactor = newLoadFactor;
        } else {
            throw new IllegalArgumentException("Load factor must be > 0 and <= 1.");
        }
    }


    public V add(K key, V value) {//belirtilen anahtar (key) ve değer (value) çiftini hash tablosuna ekler
        checkIntegrity();
        if ((key == null) || (value == null)) {
            throw new IllegalArgumentException("Cannot add null to a dictionary.");
        }

        if (!(value instanceof Movie)) {
            throw new IllegalArgumentException("Value must be a Movie object.");
        }

        Movie newFilm = (Movie) value; // Yeni film nesnesine dönüştürülüyor.

        long startTime = System.nanoTime(); // Zaman ölçümünü başlat

        int hashIndex = simpleSummationHash(key) % tableSize;


        if (hashIndex < 0) {
            hashIndex += tableSize;
        }

        while (hashTable[hashIndex] != null && !hashTable[hashIndex].getKey().equals(key)) {
            collisionCount++; // Çakışma sayısını artır
            hashIndex = (hashIndex + 1) % tableSize;
        }

        if (hashTable[hashIndex] == null) {
            hashTable[hashIndex] = new HashNode<>(key, value);
            numberOfEntries++;
        } else {
            HashNode<K, V> existingNode = hashTable[hashIndex];
            Movie existingFilm = (Movie) existingNode.getValue();

            List<String> newPlatforms = newFilm.getPlatform();
            List<String> existingPlatforms = existingFilm.getPlatform();

            for (String platform : newPlatforms) {
                if (!existingPlatforms.contains(platform)) {
                    existingPlatforms.add(platform);
                }
            }

            Map<String, List<String>> newPlatformDilSeçenekleri = newFilm.getPlatformDilSeçenekleri();
            for (Map.Entry<String, List<String>> entry : newPlatformDilSeçenekleri.entrySet()) {
                String platform = entry.getKey();
                List<String> newLanguages = entry.getValue();


                if (existingFilm.getPlatformDilSeçenekleri().containsKey(platform)) {
                    List<String> existingLanguages = existingFilm.getPlatformDilSeçenekleri().get(platform);
                    for (String language : newLanguages) {
                        if (!existingLanguages.contains(language)) {
                            existingLanguages.add(language); // Yeni dilleri ekleme
                        }
                    }
                } else {
                    existingFilm.getPlatformDilSeçenekleri().put(platform, newLanguages);
                }
            }


            existingNode.setValue((V) existingFilm);
        }

        if (isHashTableTooFull()) {
            enlargeHashTable(); // Eğer tablo doluluğu sınırı aşarsa tabloyu büyütme
        }

        long endTime = System.nanoTime(); // Zaman ölçümünü bitirme
        totalIndexingTime += (endTime - startTime); // Toplam zamanı ekleme

        return value;
    }

    public int HashTest (K key)
    {
        return simpleSummationHash(key);
    }//Bulduğumuz hash doğrumu diye kontrol eder

    public void displayMetrics() {
        System.out.println("Table Size: " + tableSize);
        System.out.println("Number of Entries: " + numberOfEntries);
        System.out.println("Load Factor: " + loadFactor);
        System.out.println("Collision Count: " + collisionCount);
        System.out.println("Total Indexing Time: " + totalIndexingTime + " nanoseconds");
        System.out.println("Average Indexing Time per Entry: " + (numberOfEntries > 0 ? totalIndexingTime / numberOfEntries : 0) + " nanoseconds");
    }


    public V remove(K key) {//belirtilen anahtara sahip öğeyi hash tablosundan siler
        checkIntegrity();
        int hashIndex = simpleSummationHash(key) % tableSize;

        while (hashTable[hashIndex] != null) {
            if (hashTable[hashIndex].getKey().equals(key)) {
                V removedValue = hashTable[hashIndex].getValue();
                hashTable[hashIndex] = null;
                numberOfEntries--;


                int nextIndex = (hashIndex + 1) % tableSize;
                while (hashTable[nextIndex] != null) {
                    HashNode<K, V> nodeToRehash = hashTable[nextIndex];
                    hashTable[nextIndex] = null;
                    numberOfEntries--;
                    add(nodeToRehash.getKey(), nodeToRehash.getValue());
                    nextIndex = (nextIndex + 1) % tableSize;
                    collisionCount++;
                }
                return removedValue;
            }
            hashIndex = (hashIndex + 1) % tableSize;
        }

        return null;
    }


    public V getValue(K key) {//verilen anahtara karşılık gelen değeri döndürür.
        checkIntegrity();
        long startTime = System.nanoTime();

        int hashIndex = simpleSummationHash(key) % tableSize;

        while (hashTable[hashIndex] != null) {
            if (hashTable[hashIndex].getKey().equals(key)) {
                long endTime = System.nanoTime();
                totalSearchTime += (endTime - startTime);
                searchCount++;
                return hashTable[hashIndex].getValue();
            }
            hashIndex = (hashIndex + 1) % tableSize;
        }

        long endTime = System.nanoTime();
        totalSearchTime += (endTime - startTime);
        searchCount++;
        return null;
    }


    public boolean contains(K key) {//Verilen anahtarın hash tablosunda olup olmadığını kontrol eder.
        checkIntegrity();
        long startTime = System.nanoTime();

        boolean found = getValue(key) != null;

        long endTime = System.nanoTime();
        totalSearchTime += (endTime - startTime);
        searchCount++;

        return found;
    }


    public boolean isEmpty() {
        return numberOfEntries == 0;
    }

    public int getSize() {
        return numberOfEntries;
    }

    public final void clear() {
        checkIntegrity();
        for (int index = 0; index < hashTable.length; index++) {
            hashTable[index] = null;
        }
        numberOfEntries = 0;
    }


    public void enlargeHashTable() {//Eğer tablo çok dolmuşsa, bu metod tabloyu iki katına çıkartır.
        checkIntegrity();

        long startTime = System.nanoTime();

        HashNode<K, V>[] oldTable = hashTable;
        int oldSize = hashTable.length;

        int newSize = getNextPrime(2 * oldSize);
        checkSize(newSize);

        @SuppressWarnings("unchecked")
        HashNode<K, V>[] tempTable = (HashNode<K, V>[]) new HashNode[newSize];
        hashTable = tempTable;
        tableSize = newSize;
        numberOfEntries = 0;

        for (HashNode<K, V> node : oldTable) {
            if (node != null) {
                add(node.getKey(), node.getValue());
            }
        }

        long endTime = System.nanoTime();
        totalIndexingTime += (endTime - startTime);
    }


    private int simpleSummationHash(K key) {//Verilen anahtarın hash değerini hesaplayan bir fonksiyon
        String keyString = key.toString();
        int hashValue = 5381;

        for (int i = 0; i < keyString.length(); i++) {
            hashValue = ((hashValue << 5) + hashValue) + keyString.charAt(i);
        }

        return Math.abs(hashValue % tableSize);
    }


    private boolean isHashTableTooFull() {
        return numberOfEntries > loadFactor * hashTable.length;
    }

    private int getNextPrime(int integer) {
        if (integer % 2 == 0) {
            integer++;
        }
        while (!isPrime(integer)) {
            integer += 2;
        }
        return integer;
    }

    private boolean isPrime(int integer) {
        if (integer <= 1) return false;
        if (integer == 2) return true;
        if (integer % 2 == 0) return false;

        for (int i = 3; i * i <= integer; i += 2) {
            if (integer % i == 0) {
                return false;
            }
        }
        return true;
    }

    private void checkIntegrity() {
        if (!integrityOK) {
            throw new SecurityException("HashedDictionary object is corrupt.");
        }
    }

    private int checkCapacity(int capacity) {
        if (capacity < DEFAULT_CAPACITY) {
            capacity = DEFAULT_CAPACITY;
        } else if (capacity > MAX_CAPACITY) {
            throw new IllegalStateException("Attempt to create a dictionary with capacity larger than MAX_CAPACITY.");
        }
        return capacity;
    }

    private void checkSize(int size) {
        if (size > MAX_SIZE) {
            throw new IllegalStateException("Dictionary has become too large.");
        }
    }

    public Iterator<K> getKeyIterator() {
        return new KeyIterator();
    }

    public Iterator<V> getValueIterator() {
        return new ValueIterator();
    }

    private class KeyIterator implements Iterator<K> {
        private int currentIndex;
        private int numberLeft;

        private KeyIterator() {
            currentIndex = 0;
            numberLeft = numberOfEntries;
        }

        public boolean hasNext() {
            return numberLeft > 0;
        }

        public K next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            while (hashTable[currentIndex] == null) {
                currentIndex++;
            }
            K result = hashTable[currentIndex].getKey();
            currentIndex++;
            numberLeft--;
            return result;
        }

        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    private class ValueIterator implements Iterator<V> {
        private int currentIndex;
        private int numberLeft;

        private ValueIterator() {
            currentIndex = 0;
            numberLeft = numberOfEntries;
        }

        public boolean hasNext() {
            return numberLeft > 0;
        }

        public V next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            while (hashTable[currentIndex] == null) {
                currentIndex++;
            }
            V result = hashTable[currentIndex].getValue();
            currentIndex++;
            numberLeft--;
            return result;
        }

        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    private static class HashNode<K, V> {
        private K key;
        private V value;

        private HashNode(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }

        public V getValue() {
            return value;
        }

        public void setValue(V value) {
            this.value = value;
        }
    }
}