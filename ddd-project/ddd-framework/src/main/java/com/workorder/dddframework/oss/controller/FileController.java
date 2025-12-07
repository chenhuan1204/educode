package com.workorder.dddframework.oss.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcore.common.model.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.workorder.dddframework.oss.entity.FileStorage;
import com.workorder.dddframework.oss.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
@Slf4j
public class FileController {

    private final FileStorageService fileStorageService;

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public Result<FileStorage> upload(@RequestParam("file") MultipartFile file,
                                      @RequestParam(value = "uploader", defaultValue = "system") String uploader) {
        try {
            FileStorage fileStorage = fileStorageService.upload(file, uploader);
            return Result.success(fileStorage);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 文件下载
     */
    @GetMapping("/download/{fileId}")
    public void download(@PathVariable Long fileId, HttpServletResponse response) {
        try {
            fileStorageService.download(fileId, response);
        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new RuntimeException("文件下载失败");
        }
    }

    /**
     * 获取文件访问URL
     */
    @GetMapping("/url/{fileId}")
    public Result<String> getFileUrl(@PathVariable Long fileId) {
        try {
            String url = fileStorageService.getFileUrl(fileId);
            return Result.success(url);
        } catch (Exception e) {
            log.error("获取文件URL失败", e);
            return Result.error("获取文件URL失败");
        }
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{fileId}")
    public Result<Boolean> deleteFile(@PathVariable Long fileId) {
        try {
            boolean result = fileStorageService.deleteFile(fileId);
            return result ? Result.success(true) : Result.error("文件不存在");
        } catch (Exception e) {
            log.error("文件删除失败", e);
            return Result.error("文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询文件列表
     */
    @GetMapping("/page")
    public Result<IPage<FileStorage>> getFilePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String fileName,
            @RequestParam(required = false) String fileType) {

        Page<FileStorage> page = new Page<>(current, size);
        IPage<FileStorage> result = fileStorageService.getFilePage(page, fileName, fileType);
        return Result.success(result);
    }
}
