package com.zkzx.platform.controller;

import com.zkzx.platform.common.ApiResponse;
import com.zkzx.platform.common.BusinessException;
import com.zkzx.platform.entity.Attachment;
import com.zkzx.platform.mapper.AttachmentMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/attachments")
public class AttachmentController {
    private final AttachmentMapper mapper;
    private final Path uploadDir;
    private static final Set<String> ALLOWED_OWNER_TYPES = Set.of("business", "test_item", "reference", "tool");

    public AttachmentController(AttachmentMapper mapper, @Value("${app.upload-dir}") String uploadDir) {
        this.mapper = mapper;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @PostMapping("/upload")
    public ApiResponse<Attachment> upload(@RequestParam MultipartFile file,
            @RequestParam(required = false) String ownerType,
            @RequestParam(required = false) Long ownerId) throws IOException {
        if (file.isEmpty()) {
            throw new BusinessException(400, "上传文件不能为空");
        }
        String normalizedOwnerType = ownerType == null || ownerType.isBlank() ? "tool" : ownerType;
        if (!ALLOWED_OWNER_TYPES.contains(normalizedOwnerType)) {
            throw new BusinessException(400, "附件所属类型不正确");
        }
        LocalDate today = LocalDate.now();
        Path dir = uploadDir.resolve(Path.of(String.valueOf(today.getYear()), String.format("%02d", today.getMonthValue()), String.format("%02d", today.getDayOfMonth())));
        Files.createDirectories(dir);
        String originalName = Path.of(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename()).getFileName().toString();
        String safeName = System.currentTimeMillis() + "-" + originalName;
        Path target = dir.resolve(safeName).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new BusinessException(400, "文件名不合法");
        }
        file.transferTo(target);
        Attachment attachment = new Attachment();
        attachment.setOwnerType(normalizedOwnerType);
        attachment.setOwnerId(ownerId == null ? 0L : ownerId);
        attachment.setFileName(originalName);
        attachment.setFileUrl(uploadDir.relativize(target).toString().replace("\\", "/"));
        attachment.setFileType(file.getContentType());
        attachment.setFileSize(file.getSize());
        attachment.setSortOrder(0);
        mapper.insert(attachment);
        return ApiResponse.success(attachment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
        Attachment attachment = mapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(404, "附件不存在");
        }
        Path file = uploadDir.resolve(attachment.getFileUrl()).normalize();
        if (!file.startsWith(uploadDir) || !Files.exists(file)) {
            throw new BusinessException(404, "文件不存在");
        }
        Resource resource = new UrlResource(file.toUri());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getFileName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mapper.deleteById(id);
        return ApiResponse.success();
    }
}
