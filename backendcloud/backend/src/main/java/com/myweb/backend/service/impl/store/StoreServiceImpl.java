package com.myweb.backend.service.impl.store;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myweb.backend.mapper.*;
import com.myweb.backend.pojo.*;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.price.PriceCalculationService;
import com.myweb.backend.service.prohibit.ProhibitService;
import com.myweb.backend.service.stock.StockService;
import com.myweb.backend.service.store.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StoreServiceImpl implements StoreService {
    @Autowired
    private SkinMapper skinMapper;
    @Autowired
    private UserSkinMapper userSkinMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SkinDiscountMapper skinDiscountMapper;
    @Autowired
    private SkinBundleMapper skinBundleMapper;
    @Autowired
    private SkinBundleItemMapper skinBundleItemMapper;
    @Autowired
    private UserSkinPurchaseRecordMapper purchaseRecordMapper;
    @Autowired
    private PriceCalculationService priceCalculationService;
    @Autowired
    private StockService stockService;
    private Map<String, String> map = new HashMap<>();
    @Autowired
    private ProhibitService prohibitService;
    
    @Override
    public JSONObject getSkinsStore(Integer page) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        
        IPage<Skin> skinIPage = new Page<>(page, 10);
        QueryWrapper<Skin> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skin> skinList = skinMapper.selectPage(skinIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();
        
        QueryWrapper<UserSkin> skinQueryWrapper = new QueryWrapper<>();
        skinQueryWrapper.eq("user_id", user.getId());
        
        List<UserSkin> userSkins = userSkinMapper.selectList(skinQueryWrapper);
        List<Integer> list1 = new ArrayList<>();
        for (UserSkin userSkin : userSkins) {
            list1.add(userSkin.getSkinId());
        }
        for (Skin skin : skinList) {
            JSONObject ans = new JSONObject();
            ans.put("skinId", skin.getId());
            ans.put("skinName", skin.getSkinName());
            ans.put("skinImg", skin.getSkinImg());
            ans.put("extraDamage", skin.getExtraDamage());
            ans.put("extraHp", skin.getExtraHp());
            ans.put("cooling", skin.getCooling());
            ans.put("price", skin.getPrice());
            ans.put("stock", skin.getStock());
            
            SkinDiscount discount = priceCalculationService.getActiveDiscount(skin.getId());
            if (discount != null) {
                int discountPrice = priceCalculationService.calculateSkinPrice(skin, discount);
                ans.put("hasDiscount", true);
                ans.put("discountPrice", discountPrice);
                ans.put("discountRate", discount.getDiscountRate());
                ans.put("discountStock", discount.getStock());
            } else {
                ans.put("hasDiscount", false);
            }
            
            if (list1.contains(skin.getId())) {
                ans.put("isBuySkin", true);
            } else {
                ans.put("isBuySkin", false);
            }
            
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("skinInfos", list);
        resp.put("record_count", list.size());
        return resp;
    }

    @Override
    public Map<String, String> buySkin(Integer skinId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        Skin skin = skinMapper.selectById(skinId);
        map = new HashMap<>();
        
        if (skin == null) {
            map.put("success_message", "皮肤不存在！！！");
            return map;
        }
        
        if (user.getMoney() < skin.getPrice()) {
            map.put("success_message", "金币不足！！！");
            return map;
        }
        
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        
        List<UserSkin> userSkins = userSkinMapper.selectList(queryWrapper);
        
        for (UserSkin u : userSkins){
            if (u.getSkinId().equals(skinId)){
                prohibitService.addUserViolationNum(user.getId());
                map.put("success_message", "已拥有！！！");
                return map;
            }
        }
        
        if (skin.getStock() != null && skin.getStock() > 0) {
            if (!stockService.decreaseSkinStock(skinId, 1)) {
                map.put("success_message", "库存不足！！！");
                return map;
            }
        }
        
        UserSkin userSkin = new UserSkin(null, user.getId(), skinId);
        userSkinMapper.insert(userSkin);
        user.setMoney(user.getMoney() - skin.getPrice());
        userMapper.updateById(user);
        
        UserSkinPurchaseRecord record = new UserSkinPurchaseRecord(null, user.getId(), skinId, null, null, 1, skin.getPrice(), new Date());
        purchaseRecordMapper.insert(record);
        
        map.put("success_message", "success");
        return map;
    }

    @Override
    @Transactional
    public Map<String, String> buySkinWithDiscount(Integer skinId, Integer discountId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        map = new HashMap<>();
        
        Skin skin = skinMapper.selectById(skinId);
        if (skin == null) {
            map.put("success_message", "皮肤不存在！！！");
            return map;
        }
        
        SkinDiscount discount = skinDiscountMapper.selectById(discountId);
        if (discount == null || !priceCalculationService.isDiscountValid(discount)) {
            map.put("success_message", "折扣无效或已过期！！！");
            return map;
        }
        
        if (!discount.getSkinId().equals(skinId)) {
            map.put("success_message", "折扣与皮肤不匹配！！！");
            return map;
        }
        
        if (discount.getLimitPerUser() != null && discount.getLimitPerUser() > 0) {
            QueryWrapper<UserSkinPurchaseRecord> recordQueryWrapper = new QueryWrapper<>();
            recordQueryWrapper.eq("user_id", user.getId())
                    .eq("discount_id", discountId);
            Long count = purchaseRecordMapper.selectCount(recordQueryWrapper);
            if (count >= discount.getLimitPerUser()) {
                map.put("success_message", "已达到限购数量！！！");
                return map;
            }
        }
        
        int finalPrice = priceCalculationService.calculateSkinPrice(skin, discount);
        if (user.getMoney() < finalPrice) {
            map.put("success_message", "金币不足！！！");
            return map;
        }
        
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        
        List<UserSkin> userSkins = userSkinMapper.selectList(queryWrapper);
        
        for (UserSkin u : userSkins){
            if (u.getSkinId().equals(skinId)){
                prohibitService.addUserViolationNum(user.getId());
                map.put("success_message", "已拥有！！！");
                return map;
            }
        }
        
        if (!stockService.decreaseDiscountStock(discountId, 1)) {
            map.put("success_message", "折扣库存不足！！！");
            return map;
        }
        
        UserSkin userSkin = new UserSkin(null, user.getId(), skinId);
        userSkinMapper.insert(userSkin);
        user.setMoney(user.getMoney() - finalPrice);
        userMapper.updateById(user);
        
        UserSkinPurchaseRecord record = new UserSkinPurchaseRecord(null, user.getId(), skinId, discountId, null, 2, finalPrice, new Date());
        purchaseRecordMapper.insert(record);
        
        map.put("success_message", "success");
        map.put("discountPrice", String.valueOf(finalPrice));
        return map;
    }

    @Override
    @Transactional
    public Map<String, String> buySkinBundle(Integer bundleId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        map = new HashMap<>();
        
        SkinBundle bundle = skinBundleMapper.selectById(bundleId);
        if (bundle == null || bundle.getStatus() != 1) {
            map.put("success_message", "套装不存在或已下架！！！");
            return map;
        }
        
        Date now = new Date();
        if (bundle.getStartTime() != null && now.before(bundle.getStartTime())) {
            map.put("success_message", "套装活动未开始！！！");
            return map;
        }
        if (bundle.getEndTime() != null && now.after(bundle.getEndTime())) {
            map.put("success_message", "套装活动已结束！！！");
            return map;
        }
        
        if (user.getMoney() < bundle.getBundlePrice()) {
            map.put("success_message", "金币不足！！！");
            return map;
        }
        
        QueryWrapper<SkinBundleItem> bundleItemQueryWrapper = new QueryWrapper<>();
        bundleItemQueryWrapper.eq("bundle_id", bundleId);
        List<SkinBundleItem> bundleItems = skinBundleItemMapper.selectList(bundleItemQueryWrapper);
        
        if (bundleItems.isEmpty()) {
            map.put("success_message", "套装内容为空！！！");
            return map;
        }
        
        QueryWrapper<UserSkin> userSkinQueryWrapper = new QueryWrapper<>();
        userSkinQueryWrapper.eq("user_id", user.getId());
        List<UserSkin> userSkins = userSkinMapper.selectList(userSkinQueryWrapper);
        List<Integer> ownedSkinIds = new ArrayList<>();
        for (UserSkin us : userSkins) {
            ownedSkinIds.add(us.getSkinId());
        }
        
        for (SkinBundleItem item : bundleItems) {
            if (ownedSkinIds.contains(item.getSkinId())) {
                map.put("success_message", "套装中包含已拥有的皮肤！！！");
                return map;
            }
        }
        
        if (!stockService.decreaseBundleStock(bundleId, 1)) {
            map.put("success_message", "套装库存不足！！！");
            return map;
        }
        
        try {
            for (SkinBundleItem item : bundleItems) {
                UserSkin userSkin = new UserSkin(null, user.getId(), item.getSkinId());
                userSkinMapper.insert(userSkin);
            }
            
            user.setMoney(user.getMoney() - bundle.getBundlePrice());
            userMapper.updateById(user);
            
            UserSkinPurchaseRecord record = new UserSkinPurchaseRecord(null, user.getId(), null, null, bundleId, 3, bundle.getBundlePrice(), new Date());
            purchaseRecordMapper.insert(record);
            
            map.put("success_message", "success");
            map.put("bundlePrice", String.valueOf(bundle.getBundlePrice()));
        } catch (Exception e) {
            stockService.increaseBundleStock(bundleId, 1);
            map.put("success_message", "购买失败，请重试！！！");
        }
        
        return map;
    }

    @Override
    public JSONObject getBundlesStore(Integer page) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        
        IPage<SkinBundle> bundleIPage = new Page<>(page, 10);
        QueryWrapper<SkinBundle> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1).orderByAsc("id");
        
        Date now = new Date();
        queryWrapper.and(w -> w.isNull("start_time").or().le("start_time", now));
        queryWrapper.and(w -> w.isNull("end_time").or().ge("end_time", now));

        List<SkinBundle> bundleList = skinBundleMapper.selectPage(bundleIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();
        
        QueryWrapper<UserSkin> userSkinQueryWrapper = new QueryWrapper<>();
        userSkinQueryWrapper.eq("user_id", user.getId());
        List<UserSkin> userSkins = userSkinMapper.selectList(userSkinQueryWrapper);
        List<Integer> ownedSkinIds = new ArrayList<>();
        for (UserSkin us : userSkins) {
            ownedSkinIds.add(us.getSkinId());
        }
        
        for (SkinBundle bundle : bundleList) {
            JSONObject ans = new JSONObject();
            ans.put("bundleId", bundle.getId());
            ans.put("bundleName", bundle.getBundleName());
            ans.put("bundleImg", bundle.getBundleImg());
            ans.put("bundlePrice", bundle.getBundlePrice());
            ans.put("originalPrice", bundle.getOriginalPrice());
            ans.put("stock", bundle.getStock());
            ans.put("description", bundle.getDescription());
            
            QueryWrapper<SkinBundleItem> bundleItemQueryWrapper = new QueryWrapper<>();
            bundleItemQueryWrapper.eq("bundle_id", bundle.getId());
            List<SkinBundleItem> bundleItems = skinBundleItemMapper.selectList(bundleItemQueryWrapper);
            
            List<JSONObject> skinInfos = new ArrayList<>();
            boolean canBuy = true;
            for (SkinBundleItem item : bundleItems) {
                Skin skin = skinMapper.selectById(item.getSkinId());
                if (skin != null) {
                    JSONObject skinJson = new JSONObject();
                    skinJson.put("skinId", skin.getId());
                    skinJson.put("skinName", skin.getSkinName());
                    skinJson.put("skinImg", skin.getSkinImg());
                    skinInfos.add(skinJson);
                    
                    if (ownedSkinIds.contains(skin.getId())) {
                        canBuy = false;
                    }
                }
            }
            ans.put("skinInfos", skinInfos);
            ans.put("canBuy", canBuy);
            
            list.add(ans);
        }
        
        JSONObject resp = new JSONObject();
        resp.put("bundleInfos", list);
        resp.put("record_count", list.size());
        return resp;
    }

    @Override
    public JSONObject getSkinDiscountInfo(Integer skinId) {
        JSONObject resp = new JSONObject();
        SkinDiscount discount = priceCalculationService.getActiveDiscount(skinId);
        if (discount != null) {
            resp.put("hasDiscount", true);
            resp.put("discountId", discount.getId());
            resp.put("discountRate", discount.getDiscountRate());
            resp.put("limitPerUser", discount.getLimitPerUser());
            resp.put("stock", discount.getStock());
            resp.put("soldCount", discount.getSoldCount());
            resp.put("startTime", discount.getStartTime());
            resp.put("endTime", discount.getEndTime());
        } else {
            resp.put("hasDiscount", false);
        }
        return resp;
    }

    @Override
    public Map<String, String> getTankSkin(Integer skinId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        map = new HashMap<>();
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        
        List<UserSkin> userSkins = userSkinMapper.selectList(queryWrapper);
        
        for (UserSkin skin : userSkins) {
            if (skin.getSkinId().equals(skinId)) {
                Skin tankSkin = skinMapper.selectById(skin.getSkinId());
                map.put("success_message", "success");
                map.put("skinId", tankSkin.getId().toString());
                map.put("extraDamage", tankSkin.getExtraDamage().toString());
                map.put("extraHp", tankSkin.getExtraHp().toString());
                map.put("cooling", tankSkin.getCooling().toString());
                return map;
            }
        }
        map.put("success_message", "切勿违规！！！");
        return map;
    }

    @Override
    public Map<String, String> updateUsingSkin(Integer skinId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        map = new HashMap<>();
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId()).eq("skin_id", skinId);
        
        if (!userSkinMapper.exists(queryWrapper)) {
            map.put("success_message", "切勿违规！！！");
            return map;
        }
        user.setUsingSkinId(skinId);
        userMapper.updateById(user);
        map.put("success_message", "success");
        return map;
    }
    
}
