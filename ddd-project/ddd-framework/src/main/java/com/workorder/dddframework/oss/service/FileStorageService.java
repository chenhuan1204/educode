package com.workorder.dddframework.oss.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddframework.oss.entity.FileStorage;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService extends IService<FileStorage> {

    /**
     * 文件上传
     */
    FileStorage upload(MultipartFile file, String uploader) throws Exception;

    /**
     * 文件下载
     */
    void download(Long fileId, HttpServletResponse response) throws Exception;

    /**
     * 获取文件访问URL
     */
    String getFileUrl(Long fileId) throws Exception;

    /**
     * 删除文件
     */
    boolean deleteFile(Long fileId) throws Exception;

    /**
     * 分页查询文件
     */
    IPage<FileStorage> getFilePage(Page<FileStorage> page, String fileName, String fileType);
}