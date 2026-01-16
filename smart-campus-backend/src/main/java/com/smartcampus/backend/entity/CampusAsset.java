package com.smartcampus.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("campus_asset")
public class CampusAsset {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资源名
     */
    private String assetName;

    /**
     * 1=教室, 2=会议室, 3=设备
     */
    private Integer category;

    /**
     * 实景图URL
     */
    private String imageUrl;

    /**
     * 资源详情描述
     */
    private String description;

    /**
     * 状态: 0=空闲, 1=占用, 2=维修中
     */
    private Integer status;

    private String location;

    private Integer capacity;

    private LocalDateTime createTime;
}
