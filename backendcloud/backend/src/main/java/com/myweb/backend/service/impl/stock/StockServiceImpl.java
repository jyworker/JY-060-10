package com.myweb.backend.service.impl.stock;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.myweb.backend.mapper.SkinBundleMapper;
import com.myweb.backend.mapper.SkinDiscountMapper;
import com.myweb.backend.mapper.SkinMapper;
import com.myweb.backend.pojo.Skin;
import com.myweb.backend.pojo.SkinBundle;
import com.myweb.backend.pojo.SkinDiscount;
import com.myweb.backend.service.stock.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockServiceImpl implements StockService {

    @Autowired
    private SkinMapper skinMapper;

    @Autowired
    private SkinDiscountMapper skinDiscountMapper;

    @Autowired
    private SkinBundleMapper skinBundleMapper;

    @Override
    @Transactional
    public boolean decreaseSkinStock(Integer skinId, int quantity) {
        UpdateWrapper<Skin> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", skinId)
                .ge("stock", quantity)
                .setSql("stock = stock - " + quantity);
        int result = skinMapper.update(null, updateWrapper);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean decreaseDiscountStock(Integer discountId, int quantity) {
        UpdateWrapper<SkinDiscount> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", discountId)
                .ge("stock", quantity)
                .setSql("stock = stock - " + quantity)
                .setSql("sold_count = sold_count + " + quantity);
        int result = skinDiscountMapper.update(null, updateWrapper);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean decreaseBundleStock(Integer bundleId, int quantity) {
        UpdateWrapper<SkinBundle> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", bundleId)
                .ge("stock", quantity)
                .setSql("stock = stock - " + quantity)
                .setSql("sold_count = sold_count + " + quantity);
        int result = skinBundleMapper.update(null, updateWrapper);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean increaseSkinStock(Integer skinId, int quantity) {
        UpdateWrapper<Skin> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", skinId)
                .setSql("stock = stock + " + quantity);
        int result = skinMapper.update(null, updateWrapper);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean increaseDiscountStock(Integer discountId, int quantity) {
        UpdateWrapper<SkinDiscount> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", discountId)
                .setSql("stock = stock + " + quantity)
                .setSql("sold_count = sold_count - " + quantity);
        int result = skinDiscountMapper.update(null, updateWrapper);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean increaseBundleStock(Integer bundleId, int quantity) {
        UpdateWrapper<SkinBundle> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", bundleId)
                .setSql("stock = stock + " + quantity)
                .setSql("sold_count = sold_count - " + quantity);
        int result = skinBundleMapper.update(null, updateWrapper);
        return result > 0;
    }

    @Override
    public Integer getSkinStock(Integer skinId) {
        Skin skin = skinMapper.selectById(skinId);
        return skin != null ? skin.getStock() : null;
    }

    @Override
    public Integer getDiscountStock(Integer discountId) {
        SkinDiscount discount = skinDiscountMapper.selectById(discountId);
        return discount != null ? discount.getStock() : null;
    }

    @Override
    public Integer getBundleStock(Integer bundleId) {
        SkinBundle bundle = skinBundleMapper.selectById(bundleId);
        return bundle != null ? bundle.getStock() : null;
    }
}
