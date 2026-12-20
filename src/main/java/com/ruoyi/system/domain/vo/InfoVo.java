package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;
import java.util.Set;
import com.ruoyi.framework.core.domain.entity.SysRole;
import com.ruoyi.framework.core.domain.entity.SysUser;

/** 当前用户信息 */
public class InfoVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private SysUser user;
    private Set<String> roles;
    private Set<String> permissions;

    public InfoVo() { }
    public InfoVo(SysUser user, Set<String> roles, Set<String> permissions)
    {
        this.user = user; this.roles = roles; this.permissions = permissions;
    }
    public SysUser getUser() { return user; }
    public void setUser(SysUser user) { this.user = user; }
    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }
    public Set<String> getPermissions() { return permissions; }
    public void setPermissions(Set<String> permissions) { this.permissions = permissions; }
}
