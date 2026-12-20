package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;
import com.ruoyi.framework.core.domain.entity.SysRole;
import com.ruoyi.framework.core.domain.entity.SysUser;
import com.ruoyi.system.domain.SysPost;

/** 用户编辑表单（用户+可选角色/岗位数据） */
public class UserFormVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private SysUser user;
    private List<SysRole> roles;
    private List<SysPost> posts;
    private List<Long> roleIds;
    private List<Long> postIds;

    public SysUser getUser() { return user; }
    public void setUser(SysUser user) { this.user = user; }
    public List<SysRole> getRoles() { return roles; }
    public void setRoles(List<SysRole> roles) { this.roles = roles; }
    public List<SysPost> getPosts() { return posts; }
    public void setPosts(List<SysPost> posts) { this.posts = posts; }
    public List<Long> getRoleIds() { return roleIds; }
    public void setRoleIds(List<Long> roleIds) { this.roleIds = roleIds; }
    public List<Long> getPostIds() { return postIds; }
    public void setPostIds(List<Long> postIds) { this.postIds = postIds; }
}
