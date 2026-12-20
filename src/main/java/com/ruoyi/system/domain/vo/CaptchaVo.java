package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonInclude;

/** 验证码返回 */
public class CaptchaVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private String uuid;
    private String img;
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private boolean captchaEnabled;

    public CaptchaVo() { }
    public CaptchaVo(String uuid, String img, boolean captchaEnabled)
    {
        this.uuid = uuid; this.img = img; this.captchaEnabled = captchaEnabled;
    }
    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
    public String getImg() { return img; }
    public void setImg(String img) { this.img = img; }
    public boolean isCaptchaEnabled() { return captchaEnabled; }
    public void setCaptchaEnabled(boolean captchaEnabled) { this.captchaEnabled = captchaEnabled; }
}
