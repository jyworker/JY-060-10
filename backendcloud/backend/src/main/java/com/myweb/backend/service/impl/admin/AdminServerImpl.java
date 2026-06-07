package com.myweb.backend.service.impl.admin;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myweb.backend.mapper.*;
import com.myweb.backend.pojo.*;
import com.myweb.backend.service.admin.AdminService;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.user.UserAddRatingService;
import com.myweb.backend.utils.Oss;
import com.myweb.backend.utils.form.SkillForm;
import com.myweb.backend.utils.form.SkinForm;
import com.myweb.backend.utils.form.UpdateUserForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminServerImpl implements AdminService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WebMessageMapper webMessageMapper;
    @Autowired
    private UserAddRatingService userAddRatingService;
    
    @Autowired
    private SkinMapper skinMapper;
    @Autowired
    private SkillMapper skillMapper;
    @Autowired
    private UserSkinMapper userSkinMapper;
    @Autowired
    private UserSkillMapper userSkillMapper;
    @Autowired
    private SkinDiscountMapper skinDiscountMapper;
    @Autowired
    private SkinBundleMapper skinBundleMapper;
    @Autowired
    private SkinBundleItemMapper skinBundleItemMapper;
    private Map<String, String> map;
    
    @Override
    public JSONObject getAllUserInfo(Integer page) {
        IPage<User> userIPage = new Page<>(page, 10);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");
        
        List<User> userList = userMapper.selectPage(userIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();
        
        for (User user : userList) {
            JSONObject ans = new JSONObject();
            ans.put("userId", user.getId());
            ans.put("userName", user.getUsername());
            ans.put("userRating", user.getRating());
            ans.put("userStatus", user.getStatus());
            ans.put("userMoney", user.getMoney());
            ans.put("userViolationNum", user.getViolationNum());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("userInfos", list);
        resp.put("record_count", userMapper.selectCount(null));
        return resp;
    }

    @Override
    public Map<String, String> updateUserStatus(Integer userId, Integer status) {
        User user = userMapper.selectById(userId);
        map = new HashMap<>();
        user.setStatus(status);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> updateBackground(MultipartFile file) {
        map = new HashMap<>();
        String photo_url = null;
        try {
            photo_url = Oss.getFileUrl(file);
        } catch (IOException e) {
            map.put("success_message", "修改失败！照片过大！");
            throw new RuntimeException(e);
        }
        WebMessage webMessage = webMessageMapper.selectOne(null);
        webMessage.setBackground(photo_url);
        webMessageMapper.updateById(webMessage);
        map.put("success_message", "success");
        map.put("background_url", photo_url);
        return map;
    }

    @Override
    public Map<String, String> updateWebTitle(String title) {
        map = new HashMap<>();
        if ("".equals(title) || title.length() == 0) {
            map.put("success_message", "网站名字不能为空！！！");
            return map;
        }
        if (title.length() >= 13) {
            map.put("success_message", "网站名字过长！！！");
        }
        
        map.put("success_message", "success");
        map.put("title", title);
        WebMessage webMessage = webMessageMapper.selectOne(null);
        webMessage.setTitle(title);
        webMessageMapper.updateById(webMessage);
        return map;
    }

    @Override
    public Map<String, String> updateUserTankSkin(Integer userId) {
 
        return null;
    }

    @Override
    public Map<String, String> updateUserRating(Integer userId, Integer score) {
        userAddRatingService.addRating(userId, score);
        return null;
    }

    @Override
    public Map<String, String> updateUserMoney(Integer userId) {
        return null;
    }

    @Override
    public Map<String, String> updateUserMessage(UpdateUserForm updateUserForm) {
        map = new HashMap<>();
        
        if (updateUserForm.getRating() > 2500 || updateUserForm.getUserId() < 0) {
            map.put("success_message", "天梯分不合适！！！");
            return map;
        }
        
        if (updateUserForm.getMoney() > 1000 || updateUserForm.getMoney() < 0) {
            map.put("success_message", "积分不合适！！！");
            return map;
        }
        
        User user = userMapper.selectById(updateUserForm.getUserId());
        user.setRating(updateUserForm.getRating());
        user.setMoney(updateUserForm.getMoney());
        user.setViolationNum(updateUserForm.getViolationNum());
        
        if (user.getViolationNum() > 3) {
            user.setStatus(-1);
        }
        if (user.getViolationNum() <= 3 && user.getStatus() != 0) {
            user.setStatus(1);
        }
        userMapper.updateById(user);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> createSkin(SkinForm sKinForm) {
        map = new HashMap<>();
        if ("".equals(sKinForm.getSkinImg()) || 
                sKinForm.getExtraDamage() < 0 || 
                sKinForm.getExtraDamage() == null ||
                sKinForm.getExtraHp() < 0 ||
                sKinForm.getExtraHp() == null ||
                sKinForm.getCooling() < 0.0 || 
                sKinForm.getCooling() > 1.0 ||
                sKinForm.getPrice() == null ||
                "".equals(sKinForm.getRole())
        ) {
            map.put("success_message", "参数有误!!!");
            return map;
        }
        
        Skin skin = new Skin(null, sKinForm.getSkinName(),sKinForm.getSkinImg(), sKinForm.getExtraDamage(), sKinForm.getExtraHp(), sKinForm.getCooling(), sKinForm.getPrice(),sKinForm.getRole(), sKinForm.getStock());
        skinMapper.insert(skin);
        map = new HashMap<>();
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> createSkill(SkillForm skillForm) {
        map = new HashMap<>();
        
        if ("".equals(skillForm.getSkillImg()) ||
                skillForm.getDamage() < 0 ||
                skillForm.getDamage() == null ||
                skillForm.getCoolingTime() < 0 ||
                skillForm.getCoolingTime() == null ||
                skillForm.getExtraSpeed() < -10 ||
                skillForm.getExtraSpeed() > 10 ||
                skillForm.getPrice() < 0 ||
                skillForm.getPrice() == null ||
                skillForm.getNeedRating() < 0 ||
                skillForm.getNeedRating() == null
        ){
            map.put("success_message", "参数有误!!!");
            return map;
        }
        
        Skill skill = new Skill(null, skillForm.getSkillName(),skillForm.getSkillImg(), 
                skillForm.getDamage(), skillForm.getCoolingTime(), skillForm.getExtraSpeed(), 
                skillForm.getPrice(), skillForm.getNeedRating());
        System.out.println(skill);
        skillMapper.insert(skill);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> updateSkin(Skin skin) {
        map = new HashMap<>();
        if (    skin.getId() == null ||
                "".equals(skin.getSkinImg()) ||
                skin.getExtraDamage() == 0 ||
                skin.getExtraDamage() == null ||
                skin.getExtraHp() == 0 ||
                skin.getExtraHp() == null ||
                skin.getCooling() <= 0.0 ||
                skin.getCooling() > 1.0 ||
                skin.getPrice() == null ||
                "".equals(skin.getRole())
        ) {
            map.put("success_message", "参数有误!!!");
            return map;
        }
        Skin skin1 = skinMapper.selectById(skin.getId());
        skin1.setSkinName(skin.getSkinName());
        if(skin.getSkinImg() != null && !skin.getSkinImg().equals("")) {
            skin.setSkinName(skin.getSkinImg());
        }
        skin1.setCooling(skin.getCooling());
        skin1.setExtraHp(skin.getExtraHp());
        skin1.setRole(skin.getRole());
        skin1.setPrice(skin.getPrice());
        skin1.setExtraDamage(skin.getExtraDamage());
        if (skin.getStock() != null) {
            skin1.setStock(skin.getStock());
        }
        
        skinMapper.updateById(skin1);
        map = new HashMap<>();
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> updateSkill(Skill skill) {
        map = new HashMap<>();

        if ("".equals(skill.getSkillImg()) ||
                skill.getDamage() < 0 ||
                skill.getDamage() == null ||
                skill.getCoolingTime() < 0 ||
                skill.getCoolingTime() == null ||
                skill.getExtraSpeed() < -10 ||
                skill.getExtraSpeed() > 10 ||
                skill.getPrice() < 0 ||
                skill.getPrice() == null ||
                skill.getNeedRating() < 0 ||
                skill.getNeedRating() == null
        ){
            map.put("success_message", "参数有误!!!");
            return map;
        }
        Skill skill1 = skillMapper.selectById(skill.getId());
        skill1.setSkillImg(skill.getSkillImg());
        if (skill1.getSkillImg() != null && !"".equals(skill1.getSkillImg()))
            skill1.setDamage(skill.getDamage());
        skill1.setCoolingTime(skill.getCoolingTime());
        skill1.setExtraSpeed(skill.getExtraSpeed());
        skill1.setPrice(skill.getPrice());
        skill1.setNeedRating(skill.getNeedRating());
        skillMapper.updateById(skill1);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public JSONObject getAllSkinInfo(Integer page) {
        IPage<Skin> skinIPage = new Page<>(page, 10);
        QueryWrapper<Skin> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skin> skinList = skinMapper.selectPage(skinIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        for (Skin skin : skinList) {
            JSONObject ans = new JSONObject();
            ans.put("skinId", skin.getId());
            ans.put("skinName", skin.getSkinName());
            ans.put("skinImg", skin.getSkinImg());
            ans.put("extraDamage", skin.getExtraDamage());
            ans.put("extraHp", skin.getExtraHp());
            ans.put("cooling", skin.getCooling());
            ans.put("price", skin.getPrice());
            ans.put("role", skin.getRole());
            ans.put("stock", skin.getStock());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("skinInfos", list);
        resp.put("record_count", skinMapper.selectCount(null));
        return resp;
    }

    @Override
    public JSONObject getAllSkillInfo(Integer page) {
        IPage<Skill> skillIPage = new Page<>(page, 10);
        QueryWrapper<Skill> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skill> skillList = skillMapper.selectPage(skillIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        for (Skill skill : skillList) {
            JSONObject ans = new JSONObject();
            ans.put("skillId", skill.getId());
            ans.put("skillName", skill.getSkillName());
            ans.put("skillImg", skill.getSkillImg());
            ans.put("skillDamage", skill.getDamage());
            ans.put("skillCoolingTime", skill.getCoolingTime());
            ans.put("skillExtraSpeed", skill.getExtraSpeed());
            ans.put("skillPrice", skill.getPrice());
            ans.put("skillNeedRating", skill.getNeedRating());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("SkillInfos", list);
        resp.put("record_count", skillMapper.selectCount(null));
        return resp;
    }

    @Override
    public Map<String, String> uploadImg(MultipartFile file) {
        Map<String, String> map = new HashMap<>();
        String photo_url = null;
        try {
            photo_url = Oss.getFileUrl(file);
        } catch (IOException e) {
            map.put("success_message", "修改失败！照片过大！");
            throw new RuntimeException(e);
        }
        
        map.put("success_message", "success");
        map.put("photo_url", photo_url);
        return map;
    }

    @Override
    public Map<String, String> deleteSkin(Integer skinId) {
        map = new HashMap<>();
        skinMapper.deleteById(skinId);
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("skin_id", skinId);
        userSkinMapper.delete(queryWrapper);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> deleteSkill(Integer skillId) {
        map = new HashMap<>();
        skillMapper.deleteById(skillId);
        QueryWrapper<UserSkill> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("skill_id", skillId);
        userSkillMapper.delete(queryWrapper);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> createSkinDiscount(SkinDiscount discount) {
        map = new HashMap<>();
        if (discount.getSkinId() == null || discount.getDiscountRate() == null || 
                discount.getStartTime() == null || discount.getEndTime() == null) {
            map.put("success_message", "参数有误!!!");
            return map;
        }
        if (discount.getDiscountRate() <= 0 || discount.getDiscountRate() > 1) {
            map.put("success_message", "折扣率必须在0-1之间!!!");
            return map;
        }
        if (discount.getEndTime().before(discount.getStartTime())) {
            map.put("success_message", "结束时间不能早于开始时间!!!");
            return map;
        }
        if (discount.getSoldCount() == null) {
            discount.setSoldCount(0);
        }
        if (discount.getStatus() == null) {
            discount.setStatus(1);
        }
        skinDiscountMapper.insert(discount);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> updateSkinDiscount(SkinDiscount discount) {
        map = new HashMap<>();
        if (discount.getId() == null) {
            map.put("success_message", "参数有误!!!");
            return map;
        }
        SkinDiscount existDiscount = skinDiscountMapper.selectById(discount.getId());
        if (existDiscount == null) {
            map.put("success_message", "折扣不存在!!!");
            return map;
        }
        if (discount.getSkinId() != null) {
            existDiscount.setSkinId(discount.getSkinId());
        }
        if (discount.getDiscountRate() != null) {
            if (discount.getDiscountRate() <= 0 || discount.getDiscountRate() > 1) {
                map.put("success_message", "折扣率必须在0-1之间!!!");
                return map;
            }
            existDiscount.setDiscountRate(discount.getDiscountRate());
        }
        if (discount.getStartTime() != null) {
            existDiscount.setStartTime(discount.getStartTime());
        }
        if (discount.getEndTime() != null) {
            if (discount.getEndTime().before(existDiscount.getStartTime())) {
                map.put("success_message", "结束时间不能早于开始时间!!!");
                return map;
            }
            existDiscount.setEndTime(discount.getEndTime());
        }
        if (discount.getLimitPerUser() != null) {
            existDiscount.setLimitPerUser(discount.getLimitPerUser());
        }
        if (discount.getStock() != null) {
            existDiscount.setStock(discount.getStock());
        }
        if (discount.getStatus() != null) {
            existDiscount.setStatus(discount.getStatus());
        }
        skinDiscountMapper.updateById(existDiscount);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> deleteSkinDiscount(Integer discountId) {
        map = new HashMap<>();
        skinDiscountMapper.deleteById(discountId);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public JSONObject getAllSkinDiscountInfo(Integer page) {
        IPage<SkinDiscount> discountIPage = new Page<>(page, 10);
        QueryWrapper<SkinDiscount> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");

        List<SkinDiscount> discountList = skinDiscountMapper.selectPage(discountIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        for (SkinDiscount discount : discountList) {
            JSONObject ans = new JSONObject();
            ans.put("discountId", discount.getId());
            ans.put("skinId", discount.getSkinId());
            ans.put("discountRate", discount.getDiscountRate());
            ans.put("startTime", discount.getStartTime());
            ans.put("endTime", discount.getEndTime());
            ans.put("limitPerUser", discount.getLimitPerUser());
            ans.put("stock", discount.getStock());
            ans.put("soldCount", discount.getSoldCount());
            ans.put("status", discount.getStatus());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("discountInfos", list);
        resp.put("record_count", skinDiscountMapper.selectCount(null));
        return resp;
    }

    @Override
    @Transactional
    public Map<String, String> createSkinBundle(SkinBundle bundle, List<Integer> skinIds) {
        map = new HashMap<>();
        if (bundle.getBundleName() == null || bundle.getBundlePrice() == null || 
                skinIds == null || skinIds.isEmpty()) {
            map.put("success_message", "参数有误!!!");
            return map;
        }
        if (bundle.getSoldCount() == null) {
            bundle.setSoldCount(0);
        }
        if (bundle.getStatus() == null) {
            bundle.setStatus(1);
        }
        
        int originalPrice = 0;
        for (Integer skinId : skinIds) {
            Skin skin = skinMapper.selectById(skinId);
            if (skin != null) {
                originalPrice += skin.getPrice();
            }
        }
        bundle.setOriginalPrice(originalPrice);
        
        skinBundleMapper.insert(bundle);
        
        for (Integer skinId : skinIds) {
            SkinBundleItem item = new SkinBundleItem(null, bundle.getId(), skinId);
            skinBundleItemMapper.insert(item);
        }
        
        map.put("success_message", "success");
        return map;
    }

    @Override
    @Transactional
    public Map<String, String> updateSkinBundle(SkinBundle bundle, List<Integer> skinIds) {
        map = new HashMap<>();
        if (bundle.getId() == null) {
            map.put("success_message", "参数有误!!!");
            return map;
        }
        SkinBundle existBundle = skinBundleMapper.selectById(bundle.getId());
        if (existBundle == null) {
            map.put("success_message", "套装不存在!!!");
            return map;
        }
        
        if (bundle.getBundleName() != null) {
            existBundle.setBundleName(bundle.getBundleName());
        }
        if (bundle.getBundleImg() != null) {
            existBundle.setBundleImg(bundle.getBundleImg());
        }
        if (bundle.getBundlePrice() != null) {
            existBundle.setBundlePrice(bundle.getBundlePrice());
        }
        if (bundle.getStartTime() != null) {
            existBundle.setStartTime(bundle.getStartTime());
        }
        if (bundle.getEndTime() != null) {
            existBundle.setEndTime(bundle.getEndTime());
        }
        if (bundle.getStock() != null) {
            existBundle.setStock(bundle.getStock());
        }
        if (bundle.getStatus() != null) {
            existBundle.setStatus(bundle.getStatus());
        }
        if (bundle.getDescription() != null) {
            existBundle.setDescription(bundle.getDescription());
        }
        
        if (skinIds != null && !skinIds.isEmpty()) {
            QueryWrapper<SkinBundleItem> deleteWrapper = new QueryWrapper<>();
            deleteWrapper.eq("bundle_id", bundle.getId());
            skinBundleItemMapper.delete(deleteWrapper);
            
            int originalPrice = 0;
            for (Integer skinId : skinIds) {
                Skin skin = skinMapper.selectById(skinId);
                if (skin != null) {
                    originalPrice += skin.getPrice();
                }
                SkinBundleItem item = new SkinBundleItem(null, bundle.getId(), skinId);
                skinBundleItemMapper.insert(item);
            }
            existBundle.setOriginalPrice(originalPrice);
        }
        
        skinBundleMapper.updateById(existBundle);
        map.put("success_message", "success");
        return map;
    }

    @Override
    @Transactional
    public Map<String, String> deleteSkinBundle(Integer bundleId) {
        map = new HashMap<>();
        skinBundleMapper.deleteById(bundleId);
        QueryWrapper<SkinBundleItem> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.eq("bundle_id", bundleId);
        skinBundleItemMapper.delete(deleteWrapper);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public JSONObject getAllSkinBundleInfo(Integer page) {
        IPage<SkinBundle> bundleIPage = new Page<>(page, 10);
        QueryWrapper<SkinBundle> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");

        List<SkinBundle> bundleList = skinBundleMapper.selectPage(bundleIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        for (SkinBundle bundle : bundleList) {
            JSONObject ans = new JSONObject();
            ans.put("bundleId", bundle.getId());
            ans.put("bundleName", bundle.getBundleName());
            ans.put("bundleImg", bundle.getBundleImg());
            ans.put("bundlePrice", bundle.getBundlePrice());
            ans.put("originalPrice", bundle.getOriginalPrice());
            ans.put("startTime", bundle.getStartTime());
            ans.put("endTime", bundle.getEndTime());
            ans.put("stock", bundle.getStock());
            ans.put("soldCount", bundle.getSoldCount());
            ans.put("status", bundle.getStatus());
            ans.put("description", bundle.getDescription());
            
            QueryWrapper<SkinBundleItem> itemQueryWrapper = new QueryWrapper<>();
            itemQueryWrapper.eq("bundle_id", bundle.getId());
            List<SkinBundleItem> bundleItems = skinBundleItemMapper.selectList(itemQueryWrapper);
            List<Integer> skinIdList = new ArrayList<>();
            for (SkinBundleItem item : bundleItems) {
                skinIdList.add(item.getSkinId());
            }
            ans.put("skinIds", skinIdList);
            
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("bundleInfos", list);
        resp.put("record_count", skinBundleMapper.selectCount(null));
        return resp;
    }

}
