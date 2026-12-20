package com.ruoyi.framework.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * 附件存储服务
 */
public interface StorageService
{
    /**
     * 保存文件
     *
     * @param file   上传的文件
     * @param subDir 业务子目录，如 upload、avatar
     * @return 可访问的文件 URL
     */
    String store(MultipartFile file, String subDir) throws Exception;

    /**
     * 按 URL 删除文件
     */
    void delete(String url);
}
