package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;
import com.ruoyi.framework.core.domain.entity.SysRole;
import com.ruoyi.framework.core.domain.entity.SysUser;

/** 分配角色页数据 */
public class UserAuthRoleVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private SysUser user;
    private List<SysRole> roles;

    public UserAuthRoleVo() { }
    public UserAuthRoleVo(SysUser user, List<SysRole> roles) { this.user = user; this.roles = roles; }
    public SysUser getUser() { return user; }
    public void setUser(SysUser user) { this.user = user; }
    public List<SysRole> getRoles() { return roles; }
    public void setRoles(List<SysRole> roles) { this.roles = roles; }
}
