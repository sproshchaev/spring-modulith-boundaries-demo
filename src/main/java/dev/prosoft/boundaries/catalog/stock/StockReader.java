package dev.prosoft.boundaries.catalog.stock;

public interface StockReader {
    int availableUnits(String sku);
}
