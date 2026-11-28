package com.creatorhub.pattern.strategy;

import com.creatorhub.data.model.Asset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Strategy pattern: swappable sort rules for the library.
 */
public interface SortStrategy {

    List<Asset> sort(List<Asset> input);

    class ByName implements SortStrategy {
        @Override
        public List<Asset> sort(List<Asset> input) {
            List<Asset> result = new ArrayList<>(input);
            result.sort(Comparator.comparing(a -> a.name == null ? "" : a.name,
                    String.CASE_INSENSITIVE_ORDER));
            return result;
        }
    }

    class ByDate implements SortStrategy {
        @Override
        public List<Asset> sort(List<Asset> input) {
            List<Asset> result = new ArrayList<>(input);
            result.sort((a, b) -> Long.compare(b.createdAt, a.createdAt));
            return result;
        }
    }

    class BySize implements SortStrategy {
        @Override
        public List<Asset> sort(List<Asset> input) {
            List<Asset> result = new ArrayList<>(input);
            result.sort((a, b) -> Long.compare(b.size, a.size));
            return result;
        }
    }

    class ByType implements SortStrategy {
        @Override
        public List<Asset> sort(List<Asset> input) {
            List<Asset> result = new ArrayList<>(input);
            result.sort(Comparator.comparingInt(a -> a.type.ordinal()));
            return result;
        }
    }
}
