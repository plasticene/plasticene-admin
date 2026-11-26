
package com.plasticene.admin.system.dept.service.impl;

import com.plasticene.admin.system.dept.entity.Dept;
import com.plasticene.admin.system.dept.dao.DeptDAO;
import com.plasticene.admin.system.dept.service.DeptService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.dept.model.param.DeptParam;
import com.plasticene.admin.system.dept.model.query.DeptQuery;
import com.plasticene.admin.system.dept.model.vo.DeptVO;
import cn.hutool.core.collection.CollUtil;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import com.plasticene.boot.common.utils.TreeUtils;
import com.plasticene.boot.mybatis.core.query.PtcLambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.plasticene.boot.common.pojo.PageResult;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 部门
 * </p>
 *
 * @author ZFJ
 * @since 2026-01-09
 */
@Service
public class DeptServiceImpl extends ServiceImpl<DeptDAO, Dept> implements DeptService {
    @Resource
    private DeptDAO deptDAO;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(DeptParam param) {
        Dept dept = PtcBeanUtils.copy(param, Dept.class);
        dept.setOrgId(LoginUserHolder.get().getOrgId());
        deptDAO.insert(dept);
        return dept.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(DeptParam param) {
        Dept dept = PtcBeanUtils.copy(param, Dept.class);
        deptDAO.updateById(dept);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return;
        }
        deptDAO.deleteByIds(idList);
    }

    @Override
    public PageResult<DeptVO> page(DeptQuery query) {
        PtcLambdaQueryWrapper<Dept> queryWrapper = new PtcLambdaQueryWrapper<>();
        PageResult<Dept> result = deptDAO.selectPage(query, queryWrapper);
        List<DeptVO> voList = PtcBeanUtils.copyList(result.getList(), DeptVO.class);
        return new PageResult<>(voList, result.getTotal(), result.getPages());
    }

    @Override
    public DeptVO detail(Long id) {
        Dept dept = deptDAO.selectById(id);
        return PtcBeanUtils.copy(dept, DeptVO.class);
    }

    @Override
    public List<DeptVO> tree(Integer status) {
        LoginUser loginUser = LoginUserHolder.get();
        PtcLambdaQueryWrapper<Dept> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(Dept::getOrgId, loginUser.getOrgId()).eqIfPresent(Dept::getStatus, status);
        queryWrapper.orderByDesc(Dept::getId);
        List<Dept> deptList = deptDAO.selectList(queryWrapper);
        List<DeptVO> voList = PtcBeanUtils.copyList(deptList, DeptVO.class);
        return TreeUtils.listToTree(voList,
                vo -> vo.getParentId() == 0L,
                (parent, child) -> Objects.equals(parent.getId(), child.getParentId()),
                DeptVO::setChildren
                );
    }

    @Override
    public Map<Long, String> getDeptNameMap() {
        PtcLambdaQueryWrapper<Dept> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(Dept::getOrgId, LoginUserHolder.get().getOrgId());
        queryWrapper.select(Dept::getId, Dept::getName);
        List<Dept> deptList = deptDAO.selectList(queryWrapper);
        return deptList.stream().collect(Collectors.toMap(Dept::getId, Dept::getName));
    }


}
