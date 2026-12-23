package com.lsu.accounting.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lsu.accounting.entity.User;
import com.lsu.accounting.enums.UserStatus;

import java.util.List;

/**
 * 用户与审核服务接口
 */
public interface UserService extends IService<User> {

    /** 个人用户注册（初始状态为 PENDING 待审核） */
    User register(String username, String password);

    /** 用户登录（通过状态模式校验当前状态是否允许登录） */
    User login(String username, String password);

    /** 管理员审核通过 */
    User approveUser(Long userId);

    /** 管理员审核拒绝 */
    User rejectUser(Long userId);

    /** 管理员停用个人用户账号 */
    User disableUser(Long userId);

    /** 管理员重新启用账号 */
    User enableUser(Long userId);

    /** 按状态查询用户列表（status 为空时查全部） */
    List<User> listUsers(UserStatus status);

    /** 根据 ID 获取用户，不存在则抛出业务异常 */
    User getUserOrThrow(Long userId);
}
