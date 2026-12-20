package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;
import com.ruoyi.framework.core.domain.TreeSelect;

/** 角色-菜单树 */
public class RoleMenuVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private List<Long> checkedKeys;
    private List<TreeSelect> menus;

    public RoleMenuVo() { }
    public RoleMenuVo(List<Long> checkedKeys, List<TreeSelect> menus) { this.checkedKeys = checkedKeys; this.menus = menus; }
    public List<Long> getCheckedKeys() { return checkedKeys; }
    public void setCheckedKeys(List<Long> checkedKeys) { this.checkedKeys = checkedKeys; }
    public List<TreeSelect> getMenus() { return menus; }
    public void setMenus(List<TreeSelect> menus) { this.menus = menus; }
}
