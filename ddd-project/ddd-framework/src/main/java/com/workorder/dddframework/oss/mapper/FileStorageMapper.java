package com.workorder.dddframework.oss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddframework.oss.entity.FileStorage;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface FileStorageMapper extends BaseMapper<FileStorage> {

    /**
     * 根据文件哈希查找文件
     */
    @Select("SELECT * FROM file_storage WHERE file_hash = #{fileHash} AND deleted = 0")
    FileStorage selectByHash(@Param("fileHash") String fileHash);

    /**
     * 分页查询文件列表
     */
    IPage<FileStorage> selectFilePage(Page<FileStorage> page,
                                      @Param("fileName") String fileName,
                                      @Param("fileType") String fileType);
}