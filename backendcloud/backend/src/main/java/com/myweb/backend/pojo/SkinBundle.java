package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkinBundle {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String bundleName;
    private String bundleImg;
    private Integer bundlePrice;
    private Integer originalPrice;
    private Date startTime;
    private Date endTime;
    private Integer stock;
    private Integer soldCount;
    private Integer status;
    private String description;
}
