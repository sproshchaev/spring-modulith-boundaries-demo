package dev.prosoft.boundaries.catalog.admin;

public interface StockAdmin {
    void adjust(String sku, int delta);
}
