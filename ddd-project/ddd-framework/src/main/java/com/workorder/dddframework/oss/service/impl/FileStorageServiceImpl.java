package com.workorder.dddframework.oss.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddframework.oss.entity.FileStorage;
import com.workorder.dddframework.oss.mapper.FileStorageMapper;
import com.workorder.dddframework.oss.service.FileStorageService;
import io.minio.*;
import io.minio.http.Method;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageServiceImpl extends ServiceImpl<FileStorageMapper, FileStorage>
        implements FileStorageService {

    private final MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String urlPrefix;
    @Value("${minio.bucket-name}")
    private String bucketName;

    @Override
    public FileStorage upload(MultipartFile file, String uploader) throws Exception {
        // 检查存储桶是否存在
        boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!found) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            // 新创建的bucket默认是私有的，需要手动设置为公开读
            log.warn("Bucket {} 不存在并已创建，请确保已将其设置为公开可读。", bucketName);
        }

        // 计算文件哈希
        String fileHash = calculateFileHash(file);

        // 检查文件是否已存在
        FileStorage existingFile = baseMapper.selectByHash(fileHash);
        if (existingFile != null) {
            return existingFile;
        }

        // 生成存储路径
        String originalFilename = file.getOriginalFilename();
        String fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
        String storagePath = generateStoragePath(originalFilename);

        // 上传到MinIO
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(storagePath)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );

        // 保存文件信息到数据库
        FileStorage fileStorage = new FileStorage();
        fileStorage.setFileName(originalFilename);
        fileStorage.setFileType(fileType);
        fileStorage.setFileSize(file.getSize());
        fileStorage.setStoragePath(storagePath);
        fileStorage.setFileHash(fileHash);
        fileStorage.setUploader(uploader);
        fileStorage.setUploadTime(new Date());
        String url = urlPrefix + "/" + bucketName + "/" + storagePath;
        fileStorage.setUrl(url);
        baseMapper.insert(fileStorage);

        // 【修改点】生成永久访问URL


        return fileStorage;
    }
    @Override
    public void download(Long fileId, HttpServletResponse response) throws Exception {
        FileStorage fileStorage = baseMapper.selectById(fileId);
        if (fileStorage == null) {
            throw new RuntimeException("文件不存在");
        }

        // 从MinIO获取文件
        InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileStorage.getStoragePath())
                        .build()
        );

        // 设置响应头
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileStorage.getFileName(), "UTF-8"));

        // 写入响应流
        IOUtils.copy(stream, response.getOutputStream());
        response.flushBuffer();
        stream.close();
    }

    @Override
    public String getFileUrl(Long fileId) throws Exception {
        FileStorage fileStorage = baseMapper.selectById(fileId);
        if (fileStorage == null) {
            throw new RuntimeException("文件不存在");
        }

        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(fileStorage.getStoragePath())
                        .expiry(60 * 60 * 24) // 1天有效期
                        .build()
        );
    }

    @Override
    public boolean deleteFile(Long fileId) throws Exception {
        FileStorage fileStorage = baseMapper.selectById(fileId);
        if (fileStorage == null) {
            return false;
        }

        // 从MinIO删除文件
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileStorage.getStoragePath())
                        .build()
        );

        // 逻辑删除数据库记录
        return this.removeById(fileId);
    }

    @Override
    public IPage<FileStorage> getFilePage(Page<FileStorage> page, String fileName, String fileType) {
        return baseMapper.selectFilePage(page, fileName, fileType);
    }

    /**
     * 计算文件哈希值
     */
    private String calculateFileHash(MultipartFile file) throws Exception {
        try (InputStream is = file.getInputStream()) {
            return DigestUtils.md5DigestAsHex(is);
        }
    }

    /**
     * 生成存储路径
     */
    private String generateStoragePath(String originalFilename) {
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        return UUID.randomUUID().toString().replace("-", "") + suffix;
    }
}
