package com.zkzx.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zkzx.platform.common.ApiResponse;
import com.zkzx.platform.common.PageResult;
import com.zkzx.platform.entity.Business;
import com.zkzx.platform.mapper.BusinessMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/business")
public class BusinessController {
    private final BusinessMapper mapper;

    public BusinessController(BusinessMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public ApiResponse<PageResult<Business>> list(String name, Integer status,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "20") Long size) {
        LambdaQueryWrapper<Business> query = new LambdaQueryWrapper<Business>()
                .like(name != null && !name.isBlank(), Business::getName, name)
                .eq(status != null, Business::getStatus, status)
                .orderByAsc(Business::getSortOrder);
        Page<Business> result = mapper.selectPage(Page.of(page, size), query);
        return ApiResponse.success(new PageResult<>(result.getTotal(), page, size, result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Business> detail(@PathVariable Long id) {
        return ApiResponse.success(mapper.selectById(id));
    }

    @PostMapping
    public ApiResponse<Business> create(@RequestBody Business entity) {
        mapper.insert(entity);
        return ApiResponse.success(entity);
    }

    @PutMapping("/{id}")
    public ApiResponse<Business> update(@PathVariable Long id, @RequestBody Business entity) {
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
