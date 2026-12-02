package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleRegistryTest {

    @Test
    void findsSameValueUsingTwoLogicallyEqualKeyInstances() {
        SampleRegistry registry = new SampleRegistry();
        SampleId putKey = new SampleId(new String("mnist-train"), 42);
        SampleId lookupKey = new SampleId(new String("mnist-train"), 42);
        DataSample sample = new DataSample("digit_7", new double[]{0.1, 0.9, 0.0});

        registry.put(putKey, sample);

        assertNotSame(putKey, lookupKey);
        assertEquals(putKey, lookupKey);
        assertTrue(registry.containsKey(lookupKey));
        assertEquals(sample, registry.get(lookupKey));
    }

    @Test
    void overwritesValueWithoutIncreasingSizeWhenPuttingEqualKey() {
        SampleRegistry registry = new SampleRegistry();
        DataSample initialSample = new DataSample("cat", new double[]{0.2, 0.8});
        DataSample updatedSample = new DataSample("dog", new double[]{0.9, 0.1});

        DataSample previous = registry.put(new SampleId("cifar-10", 7), initialSample);
        DataSample replaced = registry.put(new SampleId("cifar-10", 7), updatedSample);

        assertNull(previous);
        assertEquals(initialSample, replaced);
        assertEquals(1, registry.size());
        assertEquals(updatedSample, registry.get(new SampleId("cifar-10", 7)));
    }

    @Test
    void removesEntryAndUpdatesSizeAndContainsKey() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("iris", 15);
        DataSample sample = new DataSample("setosa", new double[]{5.1, 3.5, 1.4, 0.2});

        registry.put(id, sample);
        assertTrue(registry.containsKey(id));
        assertEquals(1, registry.size());

        DataSample removed = registry.remove(id);

        assertEquals(sample, removed);
        assertFalse(registry.containsKey(id));
        assertNull(registry.get(id));
        assertEquals(0, registry.size());
    }

    @Test
    void storesDistinctValuesWhenUnequalKeysHaveIdenticalHashCode() {
        SampleRegistry registry = new SampleRegistry();
        // В Java "Aa".hashCode() == 2112 и "BB".hashCode() == 2112, поэтому хеши ключей совпадают
        SampleId firstId = new SampleId("Aa", 1);
        SampleId secondId = new SampleId("BB", 1);
        DataSample firstSample = new DataSample("class_a", new double[]{1.0, 0.0});
        DataSample secondSample = new DataSample("class_b", new double[]{0.0, 1.0});

        assertEquals(firstId.hashCode(), secondId.hashCode());
        assertNotEquals(firstId, secondId);

        registry.put(firstId, firstSample);
        registry.put(secondId, secondSample);

        assertEquals(2, registry.size());
        assertEquals(firstSample, registry.get(firstId));
        assertEquals(secondSample, registry.get(secondId));
    }

    @Test
    void equalsReturnsFalseForNullAndObjectOfDifferentType() {
        SampleId id = new SampleId("imagenet", 100);

        assertFalse(id.equals(null));
        assertFalse(id.equals("imagenet:100"));
        assertTrue(id.equals(id));
    }

    @Test
    void demonstratesLookupFailureWhenMutableKeyIsModifiedAfterInsertion() {
        HashMap<MutableSampleKey, DataSample> map = new HashMap<>();
        MutableSampleKey key = new MutableSampleKey("iris", 1);
        DataSample sample = new DataSample("versicolor", new double[]{6.0, 2.7, 5.1, 1.6});

        map.put(key, sample);
        assertEquals(sample, map.get(key));

        // Изменяем поле ключа, участвующее в hashCode и equals, уже после вставки в HashMap
        key.setSampleNumber(99);

        // Поиск по изменённому ключу идёт в другую корзину -> null
        assertNull(map.get(key));
        // Поиск по ключу со старыми значениями находит корзину, но equals возвращает false -> null
        assertNull(map.get(new MutableSampleKey("iris", 1)));
        assertEquals(1, map.size());
    }

    @Test
    void throwsExceptionWhenRegistryArgumentsAreNull() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("iris", 1);
        DataSample sample = new DataSample("setosa", new double[]{5.1, 3.5});

        assertThrows(IllegalArgumentException.class, () -> registry.put(null, sample));
        assertThrows(IllegalArgumentException.class, () -> registry.put(id, null));
        assertThrows(IllegalArgumentException.class, () -> registry.get(null));
        assertThrows(IllegalArgumentException.class, () -> registry.remove(null));
        assertThrows(IllegalArgumentException.class, () -> registry.containsKey(null));
    }

  
    private static final class MutableSampleKey {
        private final String datasetName;
        private int sampleNumber;

        private MutableSampleKey(String datasetName, int sampleNumber) {
            this.datasetName = datasetName;
            this.sampleNumber = sampleNumber;
        }

        private void setSampleNumber(int sampleNumber) {
            this.sampleNumber = sampleNumber;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            MutableSampleKey that = (MutableSampleKey) o;
            return sampleNumber == that.sampleNumber
                    && Objects.equals(datasetName, that.datasetName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(datasetName, sampleNumber);
        }
    }
}
