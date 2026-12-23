package com.lsu.accounting.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsu.accounting.common.BizException;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserRole;
import com.lsu.accounting.enums.UserStatus;
import com.lsu.accounting.mapper.UserMapper;
import com.lsu.accounting.pattern.observer.UserStatusChangedEvent;
import com.lsu.accounting.pattern.state.UserStateContext;
import com.lsu.accounting.service.UserService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户与审核服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final ApplicationEventPublisher eventPublisher;

    public UserServiceImpl(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public User register(String username, String password) {
        if (lambdaQuery().eq(User::getUsername, username).exists()) {
            throw new BizException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(UserRole.USER);
        user.setStatus(UserStatus.PENDING);
        save(user);
        return user;
    }

    @Override
    public User login(String username, String password) {
        User user = lambdaQuery().eq(User::getUsername, username).one();
        if (user == null || !user.getPassword().equals(password)) {
            throw new BizException("用户名或密码错误");
        }
        // 状态模式：委托给当前状态对象校验是否允许登录
        UserStateContext.of(user.getStatus()).checkLogin();
        return user;
    }

    @Override
    @Transactional
    public User approveUser(Long userId) {
        User user = getUserOrThrow(userId);
        UserStatus oldStatus = user.getStatus();
        UserStateContext.of(oldStatus).approve(user);
        updateById(user);
        eventPublisher.publishEvent(new UserStatusChangedEvent(
                this, user.getId(), user.getUsername(), oldStatus, user.getStatus(), "APPROVE_USER"));
        return user;
    }

    @Override
    @Transactional
    public User rejectUser(Long userId) {
        User user = getUserOrThrow(userId);
        UserStatus oldStatus = user.getStatus();
        UserStateContext.of(oldStatus).reject(user);
        updateById(user);
        eventPublisher.publishEvent(new UserStatusChangedEvent(
                this, user.getId(), user.getUsername(), oldStatus, user.getStatus(), "REJECT_USER"));
        return user;
    }

    @Override
    @Transactional
    public User disableUser(Long userId) {
        User user = getUserOrThrow(userId);
        if (user.getRole() == UserRole.ADMIN) {
            throw new BizException("不可停用管理员账号");
        }
        UserStatus oldStatus = user.getStatus();
        UserStateContext.of(oldStatus).disable(user);
        updateById(user);
        eventPublisher.publishEvent(new UserStatusChangedEvent(
                this, user.getId(), user.getUsername(), oldStatus, user.getStatus(), "DISABLE_USER"));
        return user;
    }

    @Override
    @Transactional
    public User enableUser(Long userId) {
        User user = getUserOrThrow(userId);
        UserStatus oldStatus = user.getStatus();
        UserStateContext.of(oldStatus).enable(user);
        updateById(user);
        eventPublisher.publishEvent(new UserStatusChangedEvent(
                this, user.getId(), user.getUsername(), oldStatus, user.getStatus(), "ENABLE_USER"));
        return user;
    }

    @Override
    public List<User> listUsers(UserStatus status) {
        return lambdaQuery()
                .eq(status != null, User::getStatus, status)
                .list();
    }

    @Override
    public User getUserOrThrow(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }
}
