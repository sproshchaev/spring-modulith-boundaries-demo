package dev.prosoft.boundaries.checkoutpublic;

import dev.prosoft.boundaries.catalog.CatalogStatus;
import dev.prosoft.boundaries.catalog.admin.StockAdmin;
import dev.prosoft.boundaries.catalog.internal.StockRepository;
import dev.prosoft.boundaries.catalog.stock.StockReader;

class CheckoutProbe {
    private StockReader stock;
    private StockAdmin admin;
    private CatalogStatus status;
    private StockRepository repository;
}
