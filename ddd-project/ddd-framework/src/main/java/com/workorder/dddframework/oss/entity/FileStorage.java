package com.workorder.dddframework.oss.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("file_storage")
public class FileStorage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 存储路径 (MinIO中的对象名称)
     */
    private String storagePath;

    /**
     * 文件哈希 (用于去重)
     */
    private String fileHash;

    /**
     * 访问URL
     */
    private String url;

    /**
     * 上传者
     */
    private String uploader;

    /**
     * 上传时间
     */
    private Date uploadTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer deleted;
}