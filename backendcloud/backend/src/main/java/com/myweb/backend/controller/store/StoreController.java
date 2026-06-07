package com.myweb.backend.controller.store;

import com.alibaba.fastjson.JSONObject;

import com.myweb.backend.service.store.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StoreController {
    @Autowired
    private StoreService storeService;

    @PostMapping("/api/person/getAllSkinInfo/")
    public JSONObject getStoreSkinInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return storeService.getSkinsStore(page);
    }
    @PostMapping("/api/store/buy/skin/")
    public Map<String, String> updateStoreBuySkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return storeService.buySkin(skinId);
    }
    @PostMapping("/api/store/get/tankskin/")
    public Map<String, String> getTankSkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return storeService.getTankSkin(skinId);
    }
    @PostMapping("/api/store/update/usingSkin/")
    public Map<String, String> updateTankSkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return storeService.updateUsingSkin(skinId);
    }

    @PostMapping("/api/store/buy/skin/discount/")
    public Map<String, String> buySkinWithDiscount(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        Integer discountId = Integer.valueOf(map.get("discountId"));
        return storeService.buySkinWithDiscount(skinId, discountId);
    }

    @PostMapping("/api/store/buy/bundle/")
    public Map<String, String> buySkinBundle(@RequestParam Map<String, String> map) {
        Integer bundleId = Integer.valueOf(map.get("bundleId"));
        return storeService.buySkinBundle(bundleId);
    }

    @PostMapping("/api/store/get/all/bundles/")
    public JSONObject getBundlesStore(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return storeService.getBundlesStore(page);
    }

    @PostMapping("/api/store/get/skin/discount/")
    public JSONObject getSkinDiscountInfo(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return storeService.getSkinDiscountInfo(skinId);
    }
}
