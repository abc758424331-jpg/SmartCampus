package com.smartcampus.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("campus_seat")
public class CampusSeat {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long assetId;
    private String seatNumber; // "A01"
    private Integer xCoord; // Grid X
    private Integer yCoord; // Grid Y

    /**
     * 0=普通, 1=靠窗, 2=带电源
     */
    private Integer type;

    /**
     * 0=空闲, 1=占用
     */
    private Integer status;

    private LocalDateTime createTime;
}
