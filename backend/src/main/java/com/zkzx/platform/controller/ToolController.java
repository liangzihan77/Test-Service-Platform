package com.zkzx.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zkzx.platform.common.ApiResponse;
import com.zkzx.platform.common.PageResult;
import com.zkzx.platform.dto.IdsRequest;
import com.zkzx.platform.entity.*;
import com.zkzx.platform.mapper.*;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tools")
public class ToolController {
    private final ToolMapper mapper;
    private final TestItemMapper testItemMapper;
    private final ReferenceMapper referenceMapper;
    private final TestItemToolMapper toolRelMapper;
    private final TestItemReferenceMapper refRelMapper;
    private final AttachmentMapper attachmentMapper;

    public ToolController(ToolMapper mapper, TestItemMapper testItemMapper, ReferenceMapper referenceMapper,
            TestItemToolMapper toolRelMapper, TestItemReferenceMapper refRelMapper, AttachmentMapper attachmentMapper) {
        this.mapper = mapper;
        this.testItemMapper = testItemMapper;
        this.referenceMapper = referenceMapper;
        this.toolRelMapper = toolRelMapper;
        this.refRelMapper = refRelMapper;
        this.attachmentMapper = attachmentMapper;
    }

    @GetMapping
    public ApiResponse<PageResult<ToolItem>> list(String name, String type, Integer status,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "20") Long size) {
        LambdaQueryWrapper<ToolItem> query = new LambdaQueryWrapper<ToolItem>()
                .like(name != null && !name.isBlank(), ToolItem::getName, name)
                .eq(type != null && !type.isBlank(), ToolItem::getType, type)
                .eq(status != null, ToolItem::getStatus, status)
                .orderByDesc(ToolItem::getCreatedAt);
        Page<ToolItem> result = mapper.selectPage(Page.of(page, size), query);
        return ApiResponse.success(new PageResult<>(result.getTotal(), page, size, result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        List<Long> testItemIds = toolRelMapper.selectList(new LambdaQueryWrapper<TestItemTool>().eq(TestItemTool::getToolId, id))
                .stream().map(TestItemTool::getTestItemId).toList();
        List<Long> refIds = testItemIds.isEmpty() ? List.of()
                : refRelMapper.selectList(new LambdaQueryWrapper<TestItemReference>().in(TestItemReference::getTestItemId, testItemIds))
                .stream().map(TestItemReference::getReferenceId).distinct().toList();
        return ApiResponse.success(Map.of(
                "tool", mapper.selectById(id),
                "testItems", testItemIds.isEmpty() ? List.of() : testItemMapper.selectBatchIds(testItemIds),
                "references", refIds.isEmpty() ? List.of() : referenceMapper.selectBatchIds(refIds),
                "attachments", attachmentMapper.selectList(new LambdaQueryWrapper<Attachment>()
                        .eq(Attachment::getOwnerType, "tool")
                        .eq(Attachment::getOwnerId, id))
        ));
    }

    @PostMapping
    public ApiResponse<ToolItem> create(@RequestBody ToolItem entity) {
        mapper.insert(entity);
        return ApiResponse.success(entity);
    }

    @PutMapping("/{id}")
    public ApiResponse<ToolItem> update(@PathVariable Long id, @RequestBody ToolItem entity) {
        entity.setId(id);
        mapper.updateById(entity);
        return ApiResponse.success(mapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mapper.deleteById(id);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/test-items")
    public ApiResponse<Void> addTestItems(@PathVariable Long id, @RequestBody IdsRequest request) {
        for (Long testItemId : request.testItemIds() == null ? List.<Long>of() : request.testItemIds()) {
            Long count = toolRelMapper.selectCount(new LambdaQueryWrapper<TestItemTool>()
                    .eq(TestItemTool::getToolId, id)
                    .eq(TestItemTool::getTestItemId, testItemId));
            if (count > 0) {
                continue;
            }
            TestItemTool relation = new TestItemTool();
            relation.setToolId(id);
            relation.setTestItemId(testItemId);
            toolRelMapper.insert(relation);
        }
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/test-items/{testItemId}")
    public ApiResponse<Void> deleteTestItem(@PathVariable Long id, @PathVariable Long testItemId) {
        toolRelMapper.delete(new LambdaQueryWrapper<TestItemTool>()
                .eq(TestItemTool::getToolId, id)
                .eq(TestItemTool::getTestItemId, testItemId));
        return ApiResponse.success();
    }

    @PostMapping("/{id}/references")
    public ApiResponse<Void> addReferences(@PathVariable Long id, @RequestBody IdsRequest request) {
        List<Long> testItemIds = toolRelMapper.selectList(new LambdaQueryWrapper<TestItemTool>().eq(TestItemTool::getToolId, id))
                .stream().map(TestItemTool::getTestItemId).toList();
        for (Long testItemId : testItemIds) {
            for (Long referenceId : request.referenceIds() == null ? List.<Long>of() : request.referenceIds()) {
                Long count = refRelMapper.selectCount(new LambdaQueryWrapper<TestItemReference>()
                        .eq(TestItemReference::getTestItemId, testItemId)
                        .eq(TestItemReference::getReferenceId, referenceId));
                if (count > 0) {
                    continue;
                }
                TestItemReference relation = new TestItemReference();
                relation.setTestItemId(testItemId);
                relation.setReferenceId(referenceId);
                refRelMapper.insert(relation);
            }
        }
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/references/{referenceId}")
    public ApiResponse<Void> deleteReference(@PathVariable Long id, @PathVariable Long referenceId) {
        List<Long> testItemIds = toolRelMapper.selectList(new LambdaQueryWrapper<TestItemTool>().eq(TestItemTool::getToolId, id))
                .stream().map(TestItemTool::getTestItemId).toList();
        if (!testItemIds.isEmpty()) {
            refRelMapper.delete(new LambdaQueryWrapper<TestItemReference>()
                    .in(TestItemReference::getTestItemId, testItemIds)
                    .eq(TestItemReference::getReferenceId, referenceId));
        }
        return ApiResponse.success();
    }
}
