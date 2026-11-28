package com.creatorhub.pattern.strategy;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.AssetType;
import com.creatorhub.data.model.AssetTag;

import java.util.ArrayList;
import java.util.List;

/**
 * Strategy pattern: swappable filter rules for the library.
 */
public interface FilterStrategy {

    List<Asset> filter(List<Asset> input);

    /** Keeps every asset. */
    class NoFilter implements FilterStrategy {
        @Override
        public List<Asset> filter(List<Asset> input) {
            return new ArrayList<>(input);
        }
    }

    class ByType implements FilterStrategy {
        private final AssetType type;

        public ByType(AssetType type) {
            this.type = type;
        }

        @Override
        public List<Asset> filter(List<Asset> input) {
            List<Asset> result = new ArrayList<>();
            for (Asset asset : input) {
                if (asset.type == type) {
                    result.add(asset);
                }
            }
            return result;
        }
    }

    class ByTag implements FilterStrategy {
        private final AssetTag tag;

        public ByTag(AssetTag tag) {
            this.tag = tag;
        }

        @Override
        public List<Asset> filter(List<Asset> input) {
            List<Asset> result = new ArrayList<>();
            for (Asset asset : input) {
                if (asset.tag == tag) {
                    result.add(asset);
                }
            }
            return result;
        }
    }

    /** Search by (case-insensitive) name substring. */
    class ByName implements FilterStrategy {
        private final String query;

        public ByName(String query) {
            this.query = query == null ? "" : query.toLowerCase().trim();
        }

        @Override
        public List<Asset> filter(List<Asset> input) {
            if (query.isEmpty()) {
                return new ArrayList<>(input);
            }
            List<Asset> result = new ArrayList<>();
            for (Asset asset : input) {
                if (asset.name != null && asset.name.toLowerCase().contains(query)) {
                    result.add(asset);
                }
            }
            return result;
        }
    }

    /** Composes several filters with AND semantics. */
    class All implements FilterStrategy {
        private final List<FilterStrategy> strategies;

        public All(FilterStrategy... strategies) {
            this.strategies = java.util.Arrays.asList(strategies);
        }

        @Override
        public List<Asset> filter(List<Asset> input) {
            List<Asset> result = input;
            for (FilterStrategy strategy : strategies) {
                result = strategy.filter(result);
            }
            return result;
        }
    }
}
