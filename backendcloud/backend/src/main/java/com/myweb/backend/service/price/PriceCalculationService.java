package com.myweb.backend.service.price;

import com.myweb.backend.pojo.Skin;
import com.myweb.backend.pojo.SkinBundle;
import com.myweb.backend.pojo.SkinDiscount;

import java.util.List;

public interface PriceCalculationService {
    Integer calculateSkinPrice(Skin skin, SkinDiscount discount);
    Integer calculateBundlePrice(SkinBundle bundle, List<Skin> skins);
    SkinDiscount getActiveDiscount(Integer skinId);
    boolean isDiscountValid(SkinDiscount discount);
}
