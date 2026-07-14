package com.zkzx.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zkzx.platform.common.ApiResponse;
import com.zkzx.platform.common.PageResult;
import com.zkzx.platform.entity.ReferenceItem;
import com.zkzx.platform.entity.Attachment;
import com.zkzx.platform.entity.TestItemReference;
import com.zkzx.platform.entity.TestItemTool;
import com.zkzx.platform.mapper.ReferenceMapper;
import com.zkzx.platform.mapper.AttachmentMapper;
import com.zkzx.platform.mapper.TestItemMapper;
import com.zkzx.platform.mapper.TestItemReferenceMapper;
import com.zkzx.platform.mapper.TestItemToolMapper;
import com.zkzx.platform.mapper.ToolMapper;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/references")
public class ReferenceController {
    private final ReferenceMapper mapper;
    private final TestItemReferenceMapper refRelMapper;
    private final TestItemMapper testItemMapper;
    private final TestItemToolMapper toolRelMapper;
    private final ToolMapper toolMapper;
    private final AttachmentMapper attachmentMapper;

    public ReferenceController(ReferenceMapper mapper, TestItemReferenceMapper refRelMapper,
            TestItemMapper testItemMapper, TestItemToolMapper toolRelMapper, ToolMapper toolMapper,
            AttachmentMapper attachmentMapper) {
        this.mapper = mapper;
        this.refRelMapper = refRelMapper;
        this.testItemMapper = testItemMapper;
        this.toolRelMapper = toolRelMapper;
        this.toolMapper = toolMapper;
        this.attachmentMapper = attachmentMapper;
    }

    @GetMapping
    public ApiResponse<PageResult<ReferenceItem>> list(String name, String type, Integer status,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "20") Long size) {
        LambdaQueryWrapper<ReferenceItem> query = new LambdaQueryWrapper<ReferenceItem>()
                .like(name != null && !name.isBlank(), ReferenceItem::getName, name)
                .eq(type != null && !type.isBlank(), ReferenceItem::getType, type)
                .eq(status != null, ReferenceItem::getStatus, status)
                .orderByDesc(ReferenceItem::getCreatedAt);
        Page<ReferenceItem> result = mapper.selectPage(Page.of(page, size), query);
        return ApiResponse.success(new PageResult<>(result.getTotal(), page, size, result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        List<Long> testItemIds = refRelMapper.selectList(new LambdaQueryWrapper<TestItemReference>()
                        .eq(TestItemReference::getReferenceId, id))
                .stream().map(TestItemReference::getTestItemId).toList();
        List<Long> toolIds = testItemIds.isEmpty() ? List.of()
                : toolRelMapper.selectList(new LambdaQueryWrapper<TestItemTool>().in(TestItemTool::getTestItemId, testItemIds))
                .stream().map(TestItemTool::getToolId).distinct().toList();
        return ApiResponse.success(Map.of(
                "reference", mapper.selectById(id),
                "testItems", testItemIds.isEmpty() ? List.of() : testItemMapper.selectBatchIds(testItemIds),
                "tools", toolIds.isEmpty() ? List.of() : toolMapper.selectBatchIds(toolIds),
                "attachments", attachmentMapper.selectList(new LambdaQueryWrapper<Attachment>()
                        .eq(Attachment::getOwnerType, "reference")
                        .eq(Attachment::getOwnerId, id))
        ));
    }

    @PostMapping
    public ApiResponse<ReferenceItem> create(@RequestBody ReferenceItem entity) {
        mapper.insert(entity);
        return ApiResponse.success(entity);
    }

    @PutMapping("/{id}")
    public ApiResponse<ReferenceItem> update(@PathVariable Long id, @RequestBody ReferenceItem entity) {
        entity.setId(id);
        mapper.updateById(entity);
        return ApiResponse.success(mapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mapper.deleteById(id);
        return ApiResponse.success();
    }
}
