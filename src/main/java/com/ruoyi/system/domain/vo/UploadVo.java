package com.ruoyi.system.domain.vo;

import java.io.Serializable;

/** 文件上传返回 */
public class UploadVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private String url;
    private String fileName;
    private String newFileName;
    private String originalFilename;

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getNewFileName() { return newFileName; }
    public void setNewFileName(String newFileName) { this.newFileName = newFileName; }
    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }
}
