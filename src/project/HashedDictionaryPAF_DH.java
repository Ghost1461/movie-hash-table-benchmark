package project;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class HashedDictionaryPAF_DH<K, V> implements DictionaryInterface<K, V> {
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


    public HashedDictionaryPAF_DH(double loadFactor) {
        this(DEFAULT_CAPACITY, loadFactor);
    }

    public HashedDictionaryPAF_DH(int initialCapacity, double loadFactor) {
        this.loadFactor = loadFactor;
        initialCapacity = checkCapacity(initialCapacity);
        numberOfEntries = 0;

        tableSize = getNextPrime(initialCapacity);
        checkSize(tableSize);

        @SuppressWarnings("unchecked")
        HashNode<K, V>[] temp = (HashNode<K, V>[]) new HashNode[tableSize];
        hashTable = temp;
        integrityOK = true;
    }

    public int HashTest (K key)//Hash doğru mu diye kontrol eder
    {
        return polynomialAccumulationHash(key);
    }




    public void displayHashTable() {//Hash tablosunu display eder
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

    public V add(K key, V value) {//belirtilen anahtar (key) ve değer (value) çiftini hash tablosuna ekler
        checkIntegrity();
        if ((key == null) || (value == null)) {
            throw new IllegalArgumentException("Cannot add null to a dictionary.");
        }

        if (!(value instanceof Movie)) {
            throw new IllegalArgumentException("Value must be a Film object.");
        }

        Movie newFilm = (Movie) value;

        long startTime = System.nanoTime();


        int hashIndex = polynomialAccumulationHash(key) % tableSize;



        if (hashIndex < 0) {
            hashIndex += tableSize;
        }

        boolean collisionOccurred = false;
        int step = secondHash(key);


        while (hashTable[hashIndex] != null && !hashTable[hashIndex].getKey().equals(key)) {
            collisionOccurred = true;
            hashIndex = (hashIndex + step) % tableSize;
        }

        if (collisionOccurred) {
            collisionCount++;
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
                List<String> diller = entry.getValue();

                for (String dil : diller) {
                    existingFilm.addPlatformDil(platform, dil);
                }
            }


            existingNode.setValue((V) existingFilm);
        }

        if (isHashTableTooFull()) {
            enlargeHashTable(); // Eğer tablo doluluğu sınırı aşarsa tabloyu büyüt
        }

        long endTime = System.nanoTime();  // Zaman ölçümünü bitir
        totalIndexingTime += (endTime - startTime);  // Toplam süreyi ekle

        return value;
    }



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
        int hashIndex = polynomialAccumulationHash(key) % tableSize;


        int stepSize = secondHash(key);
        while (hashTable[hashIndex] != null) {
            if (hashTable[hashIndex].getKey().equals(key)) {
                V removedValue = hashTable[hashIndex].getValue();
                hashTable[hashIndex] = null;
                numberOfEntries--;
                int nextIndex = (hashIndex + stepSize) % tableSize;
                while (hashTable[nextIndex] != null) {
                    HashNode<K, V> nodeToRehash = hashTable[nextIndex];
                    hashTable[nextIndex] = null;
                    numberOfEntries--;
                    add(nodeToRehash.getKey(), nodeToRehash.getValue());
                    nextIndex = (nextIndex + stepSize) % tableSize;
                }
                return removedValue;
            }
            hashIndex = (hashIndex + stepSize) % tableSize;
        }

        return null;
    }

    public V getValue(K key) {//verilen anahtara karşılık gelen değeri döndürür.
        checkIntegrity();
        long startTime = System.nanoTime();
        int hashIndex = polynomialAccumulationHash(key) % tableSize;

        int stepSize = secondHash(key);
        while (hashTable[hashIndex] != null) {
            if (hashTable[hashIndex].getKey().equals(key)) {
                long endTime = System.nanoTime();
                totalSearchTime += (endTime - startTime);
                searchCount++;
                return hashTable[hashIndex].getValue();
            }
            hashIndex = (hashIndex + stepSize) % tableSize;
        }

        long endTime = System.nanoTime();
        totalSearchTime += (endTime - startTime);
        searchCount++;
        return null;
    }


    public boolean contains(K key) {
        return getValue(key) != null;
    }//Verilen anahtarın hash tablosunda olup olmadığını kontrol eder.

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

    public Iterator<K> getKeyIterator() {
        return new KeyIterator();
    }

    public Iterator<V> getValueIterator() {
        return new ValueIterator();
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

    private void enlargeHashTable() {//Eğer tablo çok dolmuşsa, bu metod tabloyu iki katına çıkartır.
        checkIntegrity();

        HashNode<K, V>[] oldTable = hashTable;
        int oldSize = hashTable.length;

        int newSize = getNextPrime(2 * oldSize);
        checkSize(newSize);

        @SuppressWarnings("unchecked")
        HashNode<K, V>[] tempTable = (HashNode<K, V>[]) new HashNode[newSize];
        hashTable = tempTable;

        numberOfEntries = 0;
        tableSize = newSize;

        for (int index = 0; index < oldSize; index++) {
            if (oldTable[index] != null) {
                add(oldTable[index].getKey(), oldTable[index].getValue());
            }
        }
    }

    private int polynomialAccumulationHash(K key) {//Verilen anahtarın hash değerini hesaplayan bir fonksiyon
        String s = key.toString();
        int result = 0;

        for (int i = 0; i < s.length(); i++) {
            result = 31 * result + s.charAt(i);
        }


        return Math.abs(result);
    }



    private int secondHash(K key) {//Bu, hash çakışmalarını azaltmak amacıyla ilk hash fonksiyonunun çıktısını modüler olarak değiştirir.
        String keyString = key.toString();
        int hashValue = 0;
        int prime = 53;

        for (int i = 0; i < keyString.length(); i++) {
            hashValue = prime * hashValue + keyString.charAt(i);
        }


        int stepSize = 1 + (hashValue % (tableSize - 1));


        if (stepSize < 0) {
            stepSize += tableSize;
        }

        return stepSize;
    }


    private boolean isHashTableTooFull() {
        return numberOfEntries > (loadFactor * tableSize);
    }

    public void setLoadFactor(double newLoadFactor) {
        if (newLoadFactor <= 0 || newLoadFactor > 1) {
            throw new IllegalArgumentException("Load factor must be between 0 and 1.");
        }
        this.loadFactor = newLoadFactor;
        if (isHashTableTooFull()) {
            enlargeHashTable();
        }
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
