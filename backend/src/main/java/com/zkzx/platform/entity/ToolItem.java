package com.zkzx.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("tool")
public class ToolItem {
    private Long id;
    private String name;
    private String type;
    private String version;
    private String copyrightName;
    private String copyrightNo;
    private String description;
    private String functions;
    private Integer status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
