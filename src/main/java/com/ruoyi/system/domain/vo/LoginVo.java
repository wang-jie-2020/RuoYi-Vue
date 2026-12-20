package com.ruoyi.system.domain.vo;

import java.io.Serializable;

/** 登录成功返回 */
public class LoginVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private String token;

    public LoginVo() { }
    public LoginVo(String token) { this.token = token; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
