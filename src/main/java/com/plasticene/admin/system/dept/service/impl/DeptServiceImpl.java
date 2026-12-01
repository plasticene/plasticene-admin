
package com.plasticene.admin.system.dept.service.impl;

import com.plasticene.admin.system.dept.entity.Dept;
import com.plasticene.admin.system.dept.dao.DeptDAO;
import com.plasticene.admin.system.dept.service.DeptService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.dept.model.param.DeptParam;
import com.plasticene.admin.system.dept.model.query.DeptQuery;
import com.plasticene.admin.system.dept.model.vo.DeptVO;
import cn.hutool.core.collection.CollUtil;
import com.plasticene.admin.system.user.dao.UserDAO;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.boot.common.exception.BizException;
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
    @Resource
    private UserDAO userDAO;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(DeptParam param) {
        Long orgId = LoginUserHolder.get().getOrgId();
        checkLeader(param.getLeader(), orgId);
        Dept dept = PtcBeanUtils.copy(param, Dept.class);
        dept.setOrgId(orgId);
        deptDAO.insert(dept);
        return dept.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(DeptParam param) {
        Long orgId = LoginUserHolder.get().getOrgId();
        checkLeader(param.getLeader(), orgId);
        Dept dept = PtcBeanUtils.copy(param, Dept.class);
        dept.setLeader(null);
        deptDAO.update(dept, Wrappers.<Dept>lambdaUpdate()
                .eq(Dept::getId, param.getId())
                .eq(Dept::getOrgId, orgId)
                .set(param.isLeaderSpecified(), Dept::getLeader, param.getLeader()));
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
        Map<Long, String> leaderNames = userDAO.getNicknameMap(loginUser.getOrgId(),
                voList.stream().map(DeptVO::getLeader).toList());
        voList.forEach(vo -> {
            if (vo.getLeader() != null) {
                vo.setLeaderName(leaderNames.get(vo.getLeader()));
            }
        });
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

    private void checkLeader(Long leaderId, Long orgId) {
        if (leaderId == null) {
            return;
        }
        User leader = userDAO.selectById(leaderId);
        if (leader == null || !Objects.equals(leader.getOrgId(), orgId) || !Objects.equals(leader.getStatus(), 1)) {
            throw BizException.localized("admin.dept.invalidLeader", "部门负责人必须是当前组织的启用员工");
        }
    }
}
