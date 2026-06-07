package com.myweb.backend.service.impl.price;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myweb.backend.mapper.SkinDiscountMapper;
import com.myweb.backend.pojo.Skin;
import com.myweb.backend.pojo.SkinBundle;
import com.myweb.backend.pojo.SkinDiscount;
import com.myweb.backend.service.price.PriceCalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class PriceCalculationServiceImpl implements PriceCalculationService {

    @Autowired
    private SkinDiscountMapper skinDiscountMapper;

    @Override
    public Integer calculateSkinPrice(Skin skin, SkinDiscount discount) {
        if (discount == null || !isDiscountValid(discount)) {
            return skin.getPrice();
        }
        int discountedPrice = (int) (skin.getPrice() * discount.getDiscountRate());
        return Math.max(discountedPrice, 0);
    }

    @Override
    public Integer calculateBundlePrice(SkinBundle bundle, List<Skin> skins) {
        return bundle.getBundlePrice();
    }

    @Override
    public SkinDiscount getActiveDiscount(Integer skinId) {
        Date now = new Date();
        QueryWrapper<SkinDiscount> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("skin_id", skinId)
                .eq("status", 1)
                .le("start_time", now)
                .ge("end_time", now);
        return skinDiscountMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean isDiscountValid(SkinDiscount discount) {
        if (discount == null || discount.getStatus() != 1) {
            return false;
        }
        Date now = new Date();
        return now.after(discount.getStartTime()) && now.before(discount.getEndTime());
    }
}
