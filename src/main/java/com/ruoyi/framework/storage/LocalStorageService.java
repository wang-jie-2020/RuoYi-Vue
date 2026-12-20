package com.ruoyi.framework.storage;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.framework.config.RuoYiConfig;
import com.ruoyi.framework.utils.StringUtils;
import com.ruoyi.framework.utils.file.FileUploadUtils;
import com.ruoyi.framework.utils.file.FileUtils;

/**
 * 本地磁盘存储（原若依行为），URL 形如 /profile/upload/2026/xx.png
 */
@Service
@ConditionalOnProperty(name = "storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService
{
    @Override
    public String store(MultipartFile file, String subDir) throws Exception
    {
        String base = "avatar".equals(subDir) ? RuoYiConfig.getAvatarPath() : RuoYiConfig.getUploadPath();
        return FileUploadUtils.upload(base, file);
    }

    @Override
    public void delete(String url)
    {
        String relative = StringUtils.substringAfter(url, "/profile");
        if (StringUtils.isNotEmpty(relative))
        {
            FileUtils.deleteFile(RuoYiConfig.getProfile() + relative);
        }
    }
}
