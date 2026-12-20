package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import com.ruoyi.framework.core.domain.entity.SysUser;

/** 个人中心信息 */
public class ProfileVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private SysUser user;
    private String roleGroup;
    private String postGroup;

    public ProfileVo() { }
    public ProfileVo(SysUser user, String roleGroup, String postGroup)
    {
        this.user = user; this.roleGroup = roleGroup; this.postGroup = postGroup;
    }
    public SysUser getUser() { return user; }
    public void setUser(SysUser user) { this.user = user; }
    public String getRoleGroup() { return roleGroup; }
    public void setRoleGroup(String roleGroup) { this.roleGroup = roleGroup; }
    public String getPostGroup() { return postGroup; }
    public void setPostGroup(String postGroup) { this.postGroup = postGroup; }
}
