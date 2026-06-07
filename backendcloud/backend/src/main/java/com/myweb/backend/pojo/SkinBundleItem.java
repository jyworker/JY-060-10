package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkinBundleItem {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer bundleId;
    private Integer skinId;
}
