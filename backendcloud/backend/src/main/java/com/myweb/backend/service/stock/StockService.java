package com.myweb.backend.service.stock;

public interface StockService {
    boolean decreaseSkinStock(Integer skinId, int quantity);
    boolean decreaseDiscountStock(Integer discountId, int quantity);
    boolean decreaseBundleStock(Integer bundleId, int quantity);
    boolean increaseSkinStock(Integer skinId, int quantity);
    boolean increaseDiscountStock(Integer discountId, int quantity);
    boolean increaseBundleStock(Integer bundleId, int quantity);
    Integer getSkinStock(Integer skinId);
    Integer getDiscountStock(Integer discountId);
    Integer getBundleStock(Integer bundleId);
}
