package com.plasticene.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.dao.UserDAO;
import com.plasticene.admin.entity.User;
import com.plasticene.admin.service.UserService;
import org.springframework.stereotype.Service;

/**
 * @author ZFJ
 * @date 2025/11/7
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserDAO, User> implements UserService {
}
