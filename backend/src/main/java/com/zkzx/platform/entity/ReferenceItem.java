package com.zkzx.platform.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("`reference`")
public class ReferenceItem {
    private Long id;
    private String name;
    private String type;
    private String code;
    private String publisher;
    private LocalDate publishDate;
    private LocalDate implementDate;
    private String description;
    private String content;
    private Integer status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
