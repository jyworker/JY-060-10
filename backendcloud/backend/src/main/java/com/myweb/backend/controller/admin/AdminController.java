package com.myweb.backend.controller.admin;


import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.pojo.Skill;
import com.myweb.backend.pojo.Skin;
import com.myweb.backend.pojo.SkinBundle;
import com.myweb.backend.pojo.SkinDiscount;
import com.myweb.backend.service.admin.AdminService;
import com.myweb.backend.service.record.recentUpdate.RecentUpdateService;
import com.myweb.backend.service.user.account.GameInfoService;
import com.myweb.backend.utils.form.SkillForm;
import com.myweb.backend.utils.form.SkinForm;
import com.myweb.backend.utils.form.UpdateUserForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@PreAuthorize(value = "hasAuthority('ROLE_admin')")
public class AdminController {
    @Autowired
    private AdminService adminService;
    
    @Autowired 
    private GameInfoService gameInfoService;
    
    @Autowired 
    private RecentUpdateService recentUpdateService;
    
    @PostMapping("/api/admin/getAllUserInfo/")
    public JSONObject getAllUserInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return adminService.getAllUserInfo(page);
    }
    @PostMapping("/api/admin/updateUserStatus/")
    public Map<String, String> updateUserStatus(@RequestParam Map<String, String> map) {
        Integer userId = Integer.valueOf(map.get("userId"));
        Integer status = Integer.valueOf(map.get("status"));
        return adminService.updateUserStatus(userId, status);
    }
    @PostMapping("/api/admin/updateWebTitle/")
    public Map<String, String> updateWebTitle(@RequestParam Map<String, String> map) {
        System.out.println(map.get("title"));
        return adminService.updateWebTitle(map.get("title"));
    }
    
    @PostMapping("/api/admin/updateWebImg/")
    public Map<String, String> updateWebImg(@RequestParam("image")MultipartFile image) {
        return adminService.updateBackground(image);
    }
    
    @PostMapping("/api/admin/updateUserInfo/")
    public Map<String, String> updateUser(@RequestBody UpdateUserForm updateUserForm) {
        return adminService.updateUserMessage(updateUserForm);
    }
    @PostMapping("/api/admin/getAllSkinInfo/")
    public JSONObject getAllSkinInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return adminService.getAllSkinInfo(page);
    }
    @PostMapping("/api/admin/getAllSkillInfo/")
    public JSONObject getAllSkillInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return adminService.getAllSkillInfo(page);
    }
    
    @PostMapping("/api/admin/create/skin/")
    public Map<String, String> createSkin(@RequestParam Map<String, String> map) {
        String skinName = map.get("skinName");
        String skinImg = map.get("skinImg");
        Integer extraDamage = Integer.valueOf(map.get("extraDamage"));
        Integer extraHp = Integer.valueOf(map.get("extraHp"));
        Float cooling = Float.valueOf(map.get("cooling"));
        Integer price = Integer.valueOf(map.get("price"));
        String role = map.get("role");
        
        SkinForm skinForm = new SkinForm(skinName, skinImg, extraDamage, 
                extraHp, cooling, price, role);
        return adminService.createSkin(skinForm);
    }
    @PostMapping("/api/admin/create/skill/")
    public Map<String, String> createSkill(@RequestParam Map<String, String> map) {
        String skillName = map.get("skillName");
        String skillImg = map.get("skillImg");
        Integer skillDamage = Integer.valueOf(map.get("skillDamage"));
        Float skillCoolingTime = Float.valueOf(map.get("skillCoolingTime"));
        Integer skillExtraSpeed = Integer.valueOf(map.get("skillExtraSpeed"));
        Integer skillPrice = Integer.valueOf(map.get("skillPrice"));
        Integer skillNeedRating = Integer.valueOf(map.get("skillNeedRating"));
        SkillForm skillForm = new SkillForm(skillName, skillImg, skillDamage, skillCoolingTime,
                skillExtraSpeed, skillPrice, skillNeedRating);
        return adminService.createSkill(skillForm);
    }
    
    @PostMapping("/api/admin/update/skin/")
    public Map<String, String> updateSkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        String skinName = map.get("skinName");
        String skinImg = map.get("skinImg");
        Integer extraDamage = Integer.valueOf(map.get("extraDamage"));
        Integer extraHp = Integer.valueOf(map.get("extraHp"));
        Float cooling = Float.valueOf(map.get("cooling"));
        Integer price = Integer.valueOf(map.get("price"));
        String role = map.get("role");

        Skin skin = new Skin(skinId, skinName, skinImg, extraDamage,
                extraHp, cooling, price, role);
        return adminService.updateSkin(skin);
    }
    @PostMapping("/api/admin/update/skill/")
    public Map<String, String> updateSkill(@RequestParam Map<String, String> map) {
        Integer skillId = Integer.valueOf(map.get("skillId"));
        String skillName = map.get("skillName");
        String skillImg = map.get("skillImg");
        Integer skillDamage = Integer.valueOf(map.get("skillDamage"));
        Float skillCoolingTime = Float.valueOf(map.get("skillCoolingTime"));
        Integer skillExtraSpeed = Integer.valueOf(map.get("skillExtraSpeed"));
        Integer skillPrice = Integer.valueOf(map.get("skillPrice"));
        Integer skillNeedRating = Integer.valueOf(map.get("skillNeedRating"));
        Skill skill = new Skill(skillId ,skillName, skillImg, skillDamage, skillCoolingTime,
                skillExtraSpeed, skillPrice, skillNeedRating);
        
        return adminService.updateSkill(skill);
    }
    @PostMapping("/api/admin/upload/photo/")
    public Map<String, String> updateImg(@RequestParam(value = "image") MultipartFile file) {
        return adminService.uploadImg(file);
    }
    @PostMapping("/api/admin/delete/skin/")
    public Map<String, String> deleteSkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return adminService.deleteSkin(skinId);
    }
    @PostMapping("/api/admin/delete/skill/")
    public Map<String, String> deleteSkill(@RequestParam Map<String, String> map) {
        Integer skillId = Integer.valueOf(map.get("skillId"));
        return adminService.deleteSkill(skillId);
    }
    @PostMapping("/api/admin/update/game/info/")
    public Map<String, String> updateGameInfo(@RequestParam Map<String, String> map) {
        String key = map.get("name");
        String value = map.get("value");
        return gameInfoService.updateGameInfo(key, value);
    }
    @PostMapping("/api/admin/create/recent_update/")
    public Map<String, String> createRecentUpdate(@RequestParam Map<String, String> map) {
        return recentUpdateService.createRecentUpdate(map);
    }
    @PostMapping("/api/admin/update/recent_update/")
    public Map<String, String> updateRecentUpdate(@RequestParam Map<String, String> map) {
        return recentUpdateService.updateRecentUpdate(map);
    }
    @PostMapping("/api/admin/delete/recent_update/")
    public Map<String, String> deleteRecentUpdate(@RequestParam Map<String, String> map) {
        Integer id = Integer.valueOf(map.get("id"));
        return recentUpdateService.deleteRecentUpdate(id);
    }

    @PostMapping("/api/admin/getAllSkinDiscountInfo/")
    public JSONObject getAllSkinDiscountInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return adminService.getAllSkinDiscountInfo(page);
    }

    @PostMapping("/api/admin/create/skinDiscount/")
    public Map<String, String> createSkinDiscount(@RequestParam Map<String, String> map) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Integer skinId = Integer.valueOf(map.get("skinId"));
        Float discountRate = Float.valueOf(map.get("discountRate"));
        Date startTime = sdf.parse(map.get("startTime"));
        Date endTime = sdf.parse(map.get("endTime"));
        Integer limitPerUser = map.get("limitPerUser") != null ? Integer.valueOf(map.get("limitPerUser")) : null;
        Integer stock = map.get("stock") != null ? Integer.valueOf(map.get("stock")) : null;
        Integer status = map.get("status") != null ? Integer.valueOf(map.get("status")) : 1;

        SkinDiscount discount = new SkinDiscount(null, skinId, discountRate, startTime, endTime, limitPerUser, stock, 0, status);
        return adminService.createSkinDiscount(discount);
    }

    @PostMapping("/api/admin/update/skinDiscount/")
    public Map<String, String> updateSkinDiscount(@RequestParam Map<String, String> map) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Integer discountId = Integer.valueOf(map.get("discountId"));
        Integer skinId = map.get("skinId") != null ? Integer.valueOf(map.get("skinId")) : null;
        Float discountRate = map.get("discountRate") != null ? Float.valueOf(map.get("discountRate")) : null;
        Date startTime = map.get("startTime") != null ? sdf.parse(map.get("startTime")) : null;
        Date endTime = map.get("endTime") != null ? sdf.parse(map.get("endTime")) : null;
        Integer limitPerUser = map.get("limitPerUser") != null ? Integer.valueOf(map.get("limitPerUser")) : null;
        Integer stock = map.get("stock") != null ? Integer.valueOf(map.get("stock")) : null;
        Integer status = map.get("status") != null ? Integer.valueOf(map.get("status")) : null;

        SkinDiscount discount = new SkinDiscount(discountId, skinId, discountRate, startTime, endTime, limitPerUser, stock, null, status);
        return adminService.updateSkinDiscount(discount);
    }

    @PostMapping("/api/admin/delete/skinDiscount/")
    public Map<String, String> deleteSkinDiscount(@RequestParam Map<String, String> map) {
        Integer discountId = Integer.valueOf(map.get("discountId"));
        return adminService.deleteSkinDiscount(discountId);
    }

    @PostMapping("/api/admin/getAllSkinBundleInfo/")
    public JSONObject getAllSkinBundleInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return adminService.getAllSkinBundleInfo(page);
    }

    @PostMapping("/api/admin/create/skinBundle/")
    public Map<String, String> createSkinBundle(@RequestParam Map<String, String> map) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String bundleName = map.get("bundleName");
        String bundleImg = map.get("bundleImg");
        Integer bundlePrice = Integer.valueOf(map.get("bundlePrice"));
        Date startTime = map.get("startTime") != null ? sdf.parse(map.get("startTime")) : null;
        Date endTime = map.get("endTime") != null ? sdf.parse(map.get("endTime")) : null;
        Integer stock = map.get("stock") != null ? Integer.valueOf(map.get("stock")) : null;
        Integer status = map.get("status") != null ? Integer.valueOf(map.get("status")) : 1;
        String description = map.get("description");
        String skinIdsStr = map.get("skinIds");
        List<Integer> skinIds = new ArrayList<>();
        if (skinIdsStr != null && !skinIdsStr.isEmpty()) {
            String[] ids = skinIdsStr.split(",");
            for (String id : ids) {
                skinIds.add(Integer.valueOf(id.trim()));
            }
        }

        SkinBundle bundle = new SkinBundle(null, bundleName, bundleImg, bundlePrice, null, startTime, endTime, stock, 0, status, description);
        return adminService.createSkinBundle(bundle, skinIds);
    }

    @PostMapping("/api/admin/update/skinBundle/")
    public Map<String, String> updateSkinBundle(@RequestParam Map<String, String> map) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Integer bundleId = Integer.valueOf(map.get("bundleId"));
        String bundleName = map.get("bundleName");
        String bundleImg = map.get("bundleImg");
        Integer bundlePrice = map.get("bundlePrice") != null ? Integer.valueOf(map.get("bundlePrice")) : null;
        Date startTime = map.get("startTime") != null ? sdf.parse(map.get("startTime")) : null;
        Date endTime = map.get("endTime") != null ? sdf.parse(map.get("endTime")) : null;
        Integer stock = map.get("stock") != null ? Integer.valueOf(map.get("stock")) : null;
        Integer status = map.get("status") != null ? Integer.valueOf(map.get("status")) : null;
        String description = map.get("description");
        String skinIdsStr = map.get("skinIds");
        List<Integer> skinIds = new ArrayList<>();
        if (skinIdsStr != null && !skinIdsStr.isEmpty()) {
            String[] ids = skinIdsStr.split(",");
            for (String id : ids) {
                skinIds.add(Integer.valueOf(id.trim()));
            }
        }

        SkinBundle bundle = new SkinBundle(bundleId, bundleName, bundleImg, bundlePrice, null, startTime, endTime, stock, null, status, description);
        return adminService.updateSkinBundle(bundle, skinIds);
    }

    @PostMapping("/api/admin/delete/skinBundle/")
    public Map<String, String> deleteSkinBundle(@RequestParam Map<String, String> map) {
        Integer bundleId = Integer.valueOf(map.get("bundleId"));
        return adminService.deleteSkinBundle(bundleId);
    }
}
