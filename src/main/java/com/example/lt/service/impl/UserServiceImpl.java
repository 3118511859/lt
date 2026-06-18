package com.example.lt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.example.lt.common.Constants;
import com.example.lt.dto.LoginDto;
import com.example.lt.dto.LoginUserDTO;
import com.example.lt.dto.RegisterDTO;
import com.example.lt.entity.SysRole;
import com.example.lt.entity.User;
import com.example.lt.security.exception.BusinessException;
import com.example.lt.mapper.SysRoleMapper;
import com.example.lt.mapper.SysUserRoleMapper;
import com.example.lt.mapper.UserMapper;
import com.example.lt.service.UserService;
import com.example.lt.utils.IpUtils;
import com.example.lt.utils.JwtUtil;
import com.example.lt.utils.RedisUtil;
import com.example.lt.vo.LonginVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final RedisUtil redisUtil;
    private final JwtUtil jwtUtil;
    private final HttpServletRequest request;
    private final ObjectMapper objectMapper;
    private final IpUtils ipUtils;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    public UserServiceImpl(UserMapper userMapper,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           RedisUtil redisUtil,
                           JwtUtil jwtUtil,
                           HttpServletRequest request,
                           ObjectMapper objectMapper,
                           IpUtils ipUtils, SysUserRoleMapper userRoleMapper, SysRoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.redisUtil = redisUtil;
        this.jwtUtil = jwtUtil;
        this.request = request;
        this.objectMapper = objectMapper;
        this.ipUtils = ipUtils;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public void register(RegisterDTO dto) {
        // ✅ 优化：一次查询同时校验用户名和邮箱
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername())
                .or()
                .eq(User::getEmail, dto.getEmail());
        List<User> existUsers = userMapper.selectList(wrapper);

        for (User user : existUsers) {
            if (user.getUsername().equals(dto.getUsername())) {
                throw new BusinessException("用户名已存在");
            }
            if (user.getEmail() != null && user.getEmail().equals(dto.getEmail())) {
                throw new BusinessException("邮箱已被注册");
            }
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.isNotBlank(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setAvatar(StringUtils.isNotBlank(dto.getAvatar()) ? dto.getAvatar() : "/default-avatar.png");
        user.setOnlineStatus(0);
        user.setDelFlag(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    @Override
    public LonginVO login(LoginDto loginDTO) {
        String ip = ipUtils.getIpAddr(request);
        String errorKey = Constants.LOGIN_ERROR_LIMIT_PREFIX + ip;

        try {
            // 1. Spring Security 认证
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword());
            Authentication authentication = authenticationManager.authenticate(authToken);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            LoginUserDTO loginUser = (LoginUserDTO) authentication.getPrincipal();
            Long userId = loginUser.getId();

            // ✅ 修复1：加分布式锁，防止并发登录出现多 Token
            String lockKey = Constants.LOGIN_LOCK_PREFIX + userId;
            boolean locked = redisUtil.setIfAbsent(lockKey, "1", 5);
            if (!locked) {
                throw new BusinessException("登录中，请稍后重试");
            }

            try {
                String userCurrentTokenKey = Constants.USER_CURRENT_TOKEN_PREFIX + userId;

                // 2. 删除旧 Token
                String oldToken = redisUtil.get(userCurrentTokenKey);
                if (oldToken != null) {
                    redisUtil.delete(Constants.LOGIN_TOKEN_PREFIX + oldToken);
                    System.out.println("🗑️  删除旧 Token: " + oldToken.substring(0, Math.min(20, oldToken.length())) + "...");
                }

                // 3. 生成新 Token
                Map<String, Object> claims = new HashMap<>();
                claims.put("id", userId);
                claims.put("username", loginUser.getUsername());
                String newToken = jwtUtil.createToken(claims);

                // 4. 存 Redis
                redisUtil.set(Constants.LOGIN_TOKEN_PREFIX + newToken, userId.toString(), 7200);
                redisUtil.set(userCurrentTokenKey, newToken, 7200);
                redisUtil.set(Constants.USER_INFO_PREFIX + userId, objectMapper.writeValueAsString(loginUser), 7200);

                // 5. 清空密码错误计数
                redisUtil.delete(errorKey);
                System.out.println("✅ 登录成功，用户ID: " + userId);

                // 返回
                LonginVO vo = new LonginVO();
                vo.setToken(newToken);
                vo.setUserId(userId);
                vo.setUsername(loginUser.getUsername());
                vo.setAvatar(loginUser.getAvatar());
                return vo;

            } finally {
                redisUtil.delete(lockKey); // 释放锁
            }

        } catch (BadCredentialsException e) {
            String countStr = redisUtil.get(errorKey);
            int count = countStr == null ? 0 : Integer.parseInt(countStr);
            redisUtil.set(errorKey, String.valueOf(count + 1), 60);
            System.out.println("❌ 密码错误，计数: " + (count + 1) + "/5, IP: " + ip);
            throw new BusinessException("账号或密码错误");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    @Override
    public void logout(String token) {
        if (StringUtils.isBlank(token)) {
            return;
        }

        String redisTokenKey = Constants.LOGIN_TOKEN_PREFIX + token;
        Object userIdObj = redisUtil.get(redisTokenKey);

        if (userIdObj != null) {
            String userId = userIdObj.toString();
            // ✅ 修复2：完整清理所有 Redis Key
            redisUtil.delete(Constants.USER_INFO_PREFIX + userId);
            redisUtil.delete(Constants.USER_CURRENT_TOKEN_PREFIX + userId); // 之前漏删的
        }

        redisUtil.delete(redisTokenKey);
        SecurityContextHolder.clearContext();
        System.out.println("🚪 退出登录成功");
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return null;
        }

        // ✅ 修复3：优先走 Redis 缓存，不查数据库
        try {
            LoginUserDTO loginUser = (LoginUserDTO) authentication.getPrincipal();
            String userInfoKey = Constants.USER_INFO_PREFIX + loginUser.getId();
            String userInfoJson = redisUtil.get(userInfoKey);

            if (StringUtils.isNotBlank(userInfoJson)) {
                LoginUserDTO cached = objectMapper.readValue(userInfoJson, LoginUserDTO.class);
                User user = new User();
                BeanUtils.copyProperties(cached, user);
                user.setPassword(null);
                return user;
            }
        } catch (Exception e) {
            // 缓存失效，降级查数据库
        }

        // 缓存没命中，查数据库
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, authentication.getName());
        User user = userMapper.selectOne(wrapper);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignUserRole(Long userId, List<Long> roleIdList) {
        // 1. 校验用户是否存在、正常未删除
        User user = userMapper.selectById(userId);
        if (user == null || user.getDelFlag() == 1) {
            throw new BusinessException("用户不存在或已删除");
        }
//        if (user.getStatus() == 0) {
//            throw new BusinessException("账号已禁用，无法分配角色");
//        }

        // 2. 校验传入角色ID是否全部有效（存在、未删、启用）
        if (roleIdList != null && !roleIdList.isEmpty()) {
            long validRoleCount = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                    .in(SysRole::getId, roleIdList)
                    .eq(SysRole::getDelFlag, 0)
                    .eq(SysRole::getStatus, 1));
            if (validRoleCount != roleIdList.size()) {
                throw new BusinessException("存在无效/已删除/禁用角色，请检查");
            }
        }

        // 3. 先删除该用户所有旧角色关联
        userRoleMapper.deleteByUserId(userId);

        // 4. 批量插入新角色关联（角色列表不为空才插入）
        if (roleIdList != null && !roleIdList.isEmpty()) {
            userRoleMapper.batchInsert(userId, roleIdList);
        }

        // 5. 清理Redis缓存：删除用户登录信息，权限变更后强制重新登录刷新权限
        String userTokenKey = Constants.USER_CURRENT_TOKEN_PREFIX + userId;
        String token = redisUtil.get(userTokenKey);
        if (StringUtils.isNotBlank(token)) {
            redisUtil.delete(Constants.LOGIN_TOKEN_PREFIX + token);
            redisUtil.delete(userTokenKey);
        }
        redisUtil.delete(Constants.USER_INFO_PREFIX + userId);
    }
    /**
     * 根据用户ID封装登录用户完整权限对象
     * 业务用途：SpringSecurity登录认证时加载用户信息、角色、接口权限，填充Security上下文Principal
     * @param userId 用户主键ID
     * @return 携带角色key集合、权限标识集合的LoginUserDTO；用户不存在/已逻辑删除返回null
     */
    @Override
    public LoginUserDTO getLoginUserAuthority(Long userId) {
        // 1. 查询用户基础信息
        User user = userMapper.selectById(userId);
        // 用户不存在/已逻辑删除直接返回null
        if (user == null || user.getDelFlag() == 1) {
            return null;
        }
        // 2. 查询角色、权限
        List<String> roleKeyList = userMapper.selectRoleKeysByUserId(userId);
        List<String> permissionList = userMapper.selectPermissionByUserId(userId);

        // 3. 封装LoginUserDTO
        LoginUserDTO loginUser = new LoginUserDTO();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setNickname(user.getNickname());
        loginUser.setAvatar(user.getAvatar());
        loginUser.setSignature(user.getSignature());
        loginUser.setPhone(user.getPhone());
        loginUser.setEmail(user.getEmail());
        loginUser.setStatus(user.getStatus());
        loginUser.setLastLoginTime(user.getLastLoginTime());
        loginUser.setRoleKeyList(roleKeyList);
        loginUser.setPermissionList(permissionList);
        return loginUser;
    }
   }