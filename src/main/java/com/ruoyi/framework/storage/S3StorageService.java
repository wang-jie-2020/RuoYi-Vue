package com.ruoyi.framework.storage;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.framework.exception.file.InvalidExtensionException;
import com.ruoyi.framework.utils.file.MimeTypeUtils;
import com.ruoyi.framework.utils.uuid.IdUtils;
import com.ruoyi.framework.utils.StringUtils;

/**
 * S3 协议对象存储（MinIO 兼容），key 规则：subDir/yyyy/MM/dd/随机名.后缀
 * 仅允许白名单图片/文档后缀，沿用 FileUploadUtils 的校验标准
 */
@Service
@ConditionalOnProperty(name = "storage.type", havingValue = "s3")
public class S3StorageService implements StorageService
{
    private static final Set<String> ALLOW = new HashSet<>();
    static
    {
        for (String ext : MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION) { ALLOW.add(ext.toLowerCase()); }
        for (String ext : MimeTypeUtils.IMAGE_EXTENSION) { ALLOW.add(ext.toLowerCase()); }
    }

    private final S3Client client;
    private final StorageProperties.S3 props;

    public S3StorageService(S3Client client, StorageProperties properties)
    {
        this.client = client;
        this.props = properties.getS3();
    }

    @Override
    public String store(MultipartFile file, String subDir) throws Exception
    {
        String original = StringUtils.nvl(file.getOriginalFilename(), "");
        int dot = original.lastIndexOf('.');
        if (dot < 0 || !ALLOW.contains(original.substring(dot + 1).toLowerCase()))
        {
            throw new InvalidExtensionException(new String[0], original.substring(dot + 1), original);
        }
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String key = subDir + "/" + date + "/" + IdUtils.fastSimpleUUID() + original.substring(dot);
        try (InputStream in = file.getInputStream())
        {
            client.putObject(PutObjectRequest.builder()
                    .bucket(props.getBucket())
                    .key(key)
                    .contentType(file.getContentType())
                    .build(), RequestBody.fromInputStream(in, file.getSize()));
        }
        return StringUtils.removeEnd(props.getPublicUrl(), "/") + "/" + key;
    }

    @Override
    public void delete(String url)
    {
        String prefix = StringUtils.removeEnd(props.getPublicUrl(), "/") + "/";
        if (url != null && url.startsWith(prefix))
        {
            client.deleteObject(DeleteObjectRequest.builder().bucket(props.getBucket()).key(url.substring(prefix.length())).build());
        }
    }
}
