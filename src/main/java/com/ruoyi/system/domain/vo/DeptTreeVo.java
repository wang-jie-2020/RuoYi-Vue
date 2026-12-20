package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;
import com.ruoyi.framework.core.domain.TreeSelect;

/** 角色-部门树 */
public class DeptTreeVo implements Serializable
{
    private static final long serialVersionUID = 1L;
    private List<Long> checkedKeys;
    private List<TreeSelect> depts;

    public DeptTreeVo() { }
    public DeptTreeVo(List<Long> checkedKeys, List<TreeSelect> depts) { this.checkedKeys = checkedKeys; this.depts = depts; }
    public List<Long> getCheckedKeys() { return checkedKeys; }
    public void setCheckedKeys(List<Long> checkedKeys) { this.checkedKeys = checkedKeys; }
    public List<TreeSelect> getDepts() { return depts; }
    public void setDepts(List<TreeSelect> depts) { this.depts = depts; }
}
