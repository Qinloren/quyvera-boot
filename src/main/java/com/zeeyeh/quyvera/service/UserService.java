package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.domain.ref.UserRef;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.dto.user.UserPageQueryDto;
import com.zeeyeh.quyvera.model.dto.user.UserRegisterDto;
import com.zeeyeh.quyvera.model.dto.user.UserUpdateDto;
import com.zeeyeh.quyvera.model.vo.UserVo;

import java.util.Collection;
import java.util.List;

/**
 * 用户表 Service 服务接口
 * @author Qinloren
 * @date 2026-12-21 13:11:43
 */
public interface UserService extends IService<User> {

    /**
     * 创建用户
     * @param dto 用户创建参数
     * @return 用户信息
     */
    UserVo createUser(UserCreateDto dto);

    /**
     * 注册
     * @param dto 注册参数
     * @param registerIp 注册ip
     * @return 注册后的用户信息
     */
    UserVo registerUser(UserRegisterDto dto, String registerIp);

    /**
     * 更新用户信息
     * @param userId 用户Id
     * @param dto 更新参数
     * @return 更新后用户信息
     */
    UserVo updateUser(Long userId, UserUpdateDto dto);

    /**
     * 获取用户信息
     * @param ref 用户标识
     * @return 用户信息
     */
    UserVo getUser(UserRef ref);

    /**
     * 获取用户Id
     * @param ref 用户标识
     * @return 用户Id
     */
    Long requireUserId(UserRef ref);

    /**
     * 批量获取用户信息
     * @param userIds 用户id集合
     * @return 用户信息列表
     */
    List<UserVo> listUserByIds(Collection<Long> userIds);

    /**
     * 验证用户密码
     * @param userId 用户Id
     * @param password 密码
     * @return 是否正确
     */
    boolean verifyPassword(Long userId, String password);

    /**
     * 更新用户密码
     * @param userId 用户Id
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 更新用户最后登录信息
     * @param userId 用户Id
     * @param loginIp 登录Ip
     */
    void updateLastLogin(Long userId, String loginIp);

    /**
     * 检查用户名是否可用
     * @param username 用户名
     * @return 是否可用
     */
    boolean existsByUsername(String username);

    /**
     * 检查手机号是否可用
     * @param phone 手机号
     * @return 是否可用
     */
    boolean existsByPhone(String phone);

    /**
     * 检查邮箱是否可用
     * @param email 邮箱
     * @return 是否可用
     */
    boolean existsByEmail(String email);

    /**
     * 分页查询用户
     *
     * @param dto 分页查询参数
     * @return 用户分页结果
     */
    PageResult<UserVo> pageQuery(UserPageQueryDto dto);
}
