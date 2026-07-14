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
@RequestMapping("/api/test-items")
public class TestItemController {
    private final TestItemMapper mapper;
    private final ReferenceMapper referenceMapper;
    private final ToolMapper toolMapper;
    private final TestItemReferenceMapper refRelMapper;
    private final TestItemToolMapper toolRelMapper;
    private final AttachmentMapper attachmentMapper;

    public TestItemController(TestItemMapper mapper, ReferenceMapper referenceMapper, ToolMapper toolMapper,
            TestItemReferenceMapper refRelMapper, TestItemToolMapper toolRelMapper, AttachmentMapper attachmentMapper) {
        this.mapper = mapper;
        this.referenceMapper = referenceMapper;
        this.toolMapper = toolMapper;
        this.refRelMapper = refRelMapper;
        this.toolRelMapper = toolRelMapper;
        this.attachmentMapper = attachmentMapper;
    }

    @GetMapping
    public ApiResponse<PageResult<TestItem>> list(Long businessId, String name, Integer status,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "20") Long size) {
        LambdaQueryWrapper<TestItem> query = new LambdaQueryWrapper<TestItem>()
                .eq(businessId != null, TestItem::getBusinessId, businessId)
                .like(name != null && !name.isBlank(), TestItem::getName, name)
                .eq(status != null, TestItem::getStatus, status)
                .orderByAsc(TestItem::getSortOrder);
        Page<TestItem> result = mapper.selectPage(Page.of(page, size), query);
        return ApiResponse.success(new PageResult<>(result.getTotal(), page, size, result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        List<Long> refIds = refRelMapper.selectList(new LambdaQueryWrapper<TestItemReference>().eq(TestItemReference::getTestItemId, id))
                .stream().map(TestItemReference::getReferenceId).toList();
        List<Long> toolIds = toolRelMapper.selectList(new LambdaQueryWrapper<TestItemTool>().eq(TestItemTool::getTestItemId, id))
                .stream().map(TestItemTool::getToolId).toList();
        return ApiResponse.success(Map.of(
                "item", mapper.selectById(id),
                "references", refIds.isEmpty() ? List.of() : referenceMapper.selectBatchIds(refIds),
                "tools", toolIds.isEmpty() ? List.of() : toolMapper.selectBatchIds(toolIds),
                "attachments", attachmentMapper.selectList(new LambdaQueryWrapper<Attachment>()
                        .eq(Attachment::getOwnerType, "test_item")
                        .eq(Attachment::getOwnerId, id))
        ));
    }

    @PostMapping
    public ApiResponse<TestItem> create(@RequestBody TestItem entity) {
        mapper.insert(entity);
        return ApiResponse.success(entity);
    }

    @PutMapping("/{id}")
    public ApiResponse<TestItem> update(@PathVariable Long id, @RequestBody TestItem entity) {
        entity.setId(id);
        mapper.updateById(entity);
        return ApiResponse.success(mapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mapper.deleteById(id);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/references")
    public ApiResponse<Void> addReferences(@PathVariable Long id, @RequestBody IdsRequest request) {
        for (Long referenceId : request.referenceIds() == null ? List.<Long>of() : request.referenceIds()) {
            Long count = refRelMapper.selectCount(new LambdaQueryWrapper<TestItemReference>()
                    .eq(TestItemReference::getTestItemId, id)
                    .eq(TestItemReference::getReferenceId, referenceId));
            if (count > 0) {
                continue;
            }
            TestItemReference relation = new TestItemReference();
            relation.setTestItemId(id);
            relation.setReferenceId(referenceId);
            refRelMapper.insert(relation);
        }
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/references/{referenceId}")
    public ApiResponse<Void> deleteReference(@PathVariable Long id, @PathVariable Long referenceId) {
        refRelMapper.delete(new LambdaQueryWrapper<TestItemReference>()
                .eq(TestItemReference::getTestItemId, id)
                .eq(TestItemReference::getReferenceId, referenceId));
        return ApiResponse.success();
    }

    @PostMapping("/{id}/tools")
    public ApiResponse<Void> addTools(@PathVariable Long id, @RequestBody IdsRequest request) {
        for (Long toolId : request.toolIds() == null ? List.<Long>of() : request.toolIds()) {
            Long count = toolRelMapper.selectCount(new LambdaQueryWrapper<TestItemTool>()
                    .eq(TestItemTool::getTestItemId, id)
                    .eq(TestItemTool::getToolId, toolId));
            if (count > 0) {
                continue;
            }
            TestItemTool relation = new TestItemTool();
            relation.setTestItemId(id);
            relation.setToolId(toolId);
            toolRelMapper.insert(relation);
        }
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/tools/{toolId}")
    public ApiResponse<Void> deleteTool(@PathVariable Long id, @PathVariable Long toolId) {
        toolRelMapper.delete(new LambdaQueryWrapper<TestItemTool>()
                .eq(TestItemTool::getTestItemId, id)
                .eq(TestItemTool::getToolId, toolId));
        return ApiResponse.success();
    }
}
