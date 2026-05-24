package com.star.percalservice.service.impl;


import ch.qos.logback.core.util.StringUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.star.percalservice.mapper.TeacherMapper;
import com.star.percalservice.mapper.UserMapper;
import com.star.percalservice.model.dto.UserDTO;
import com.star.percalservice.model.entity.Teacher;
import com.star.percalservice.model.entity.User;
import com.star.percalservice.service.UserService;
import com.star.percalservice.utils.AesPasswordUtils;
import com.star.percalservice.utils.JwtTokenUtils;
import com.star.percalservice.utils.R;
import io.jsonwebtoken.lang.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/11 23:35
 */

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AesPasswordUtils aesPasswordUtils;

    @Autowired
    private TeacherMapper teacherMapper;

    @Override
    public R login(String username, String password) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNull(user)) {
            return R.error("用户名或密码错误");
        }
        try {
            if (!aesPasswordUtils.comparePasswords(user.getPassword(), password)) {
                return R.error("用户名或密码错误");
            }
        } catch (Exception e) {
            return R.error("服务器错误:" + e.getMessage());
        }
        String token = JwtTokenUtils.generateToken(user.getId());
        user.setPassword(null);
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("user", user);
        return R.ok("登录成功", map);
    }

    @Override
    public R register(User user) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        if (ObjectUtil.isNotNull(userMapper.selectOne(queryWrapper))) {
            return R.error("用户名已存在");
        }
        try {
            user.setPassword(aesPasswordUtils.encryptPassword(user.getPassword()));
        } catch (Exception e) {
            return R.error("服务器错误:" + e.getMessage());
        }
        // 注册默认角色为teacher
        user.setRole("teacher");
        userMapper.insert(user);
        // 获取到用户id
        queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        user.setId(userMapper.selectOne(queryWrapper).getId());
        // 更新教师表
        Teacher teacher = new Teacher();
        teacher.setUserId(user.getId());
        // 默认计算机学院
        teacher.setDepartment("计算机科学与技术学院");
        // 默认讲师
        teacher.setTitle("讲师");
        return teacherMapper.insert(teacher) > 0 ? R.ok("注册成功") : R.error("注册失败");
    }

    @Override
    public R list(UserDTO.UserListDTO userListDTO) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (Strings.hasLength(userListDTO.getUsername())) {
            queryWrapper.like("username", userListDTO.getUsername());
        }
        if (Strings.hasLength(userListDTO.getRealName())) {
            queryWrapper.like("real_name", userListDTO.getRealName());
        }
        if (Strings.hasLength(userListDTO.getRole())) {
            queryWrapper.eq("role", userListDTO.getRole());
        }
        return R.ok("查询成功", userMapper.selectList(queryWrapper));
    }
//一代
/*    @Override
    public R add(User user) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        if (ObjectUtil.isNotNull(userMapper.selectOne(queryWrapper))) {
            return R.error("用户名已存在");
        }
        try {
            user.setPassword(aesPasswordUtils.encryptPassword(user.getPassword()));
        } catch (Exception e) {
            return R.error("服务器错误:" + e.getMessage());
        }
        userMapper.insert(user);
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        User resUser = userMapper.selectOne(queryWrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("uid", resUser.getId());
        return R.ok("添加成功", map);
    }*/
    //二代
/*    @Override
    public R add(User user) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return R.error("用户名已存在");
        }
        try {
            user.setPassword(aesPasswordUtils.encryptPassword(user.getPassword()));
        } catch (Exception e) {
            return R.error("服务器错误:" + e.getMessage());
        }
        int rows = userMapper.insert(user);
        if (rows <= 0) {
            return R.error("添加失败，请重试");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("uid", user.getId());
        return R.ok("添加成功", map);
    }*/
    //三代
@Override
public R add(User user) {
    // 1. 检查用户名是否已存在
    QueryWrapper<User> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq("username", user.getUsername());
    if (ObjectUtil.isNotNull(userMapper.selectOne(queryWrapper))) {
        return R.error("用户名已存在");
    }
    // 2. 加密密码
    try {
        user.setPassword(aesPasswordUtils.encryptPassword(user.getPassword()));
    } catch (Exception e) {
        return R.error("服务器错误:" + e.getMessage());
    }
    // 3. 插入用户表（MyBatis-Plus 会自动回填 id）
    userMapper.insert(user);
    // 4. 返回新用户 ID
    Map<String, Object> map = new HashMap<>();
    map.put("uid", user.getId());   // 直接使用 user.getId()，无需再次查询
    return R.ok("添加成功", map);
}
//一代
/*    @Override
    public R update(User user) {
        User u = userMapper.selectById(user.getId());
        user.setPassword(u.getPassword());
        return userMapper.updateById(user) > 0 ? R.ok("修改成功") : R.error("修改失败");
    }*/

    @Override
    public R update(User user) {
        // 1. 检查用户是否存在，并获取原密码
        User existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            return R.error("用户不存在");
        }

        // 2. 保护密码字段
        user.setPassword(existingUser.getPassword());

        // 3. 执行更新（可考虑乐观锁）
        int rows = userMapper.updateById(user);
        if (rows <= 0) {
            return R.error("修改失败，请检查是否有字段变更");
        }
        return R.ok("修改成功");
    }
    @Override
    public R changePassword(Integer id, String password) {
        try {
            User user = userMapper.selectById(id);
            user.setPassword(aesPasswordUtils.encryptPassword(password));
            return userMapper.updateById(user) > 0 ? R.ok("修改成功") : R.error("修改失败");
        } catch (Exception e) {
            return R.error("服务器错误:" + e.getMessage());
        }
    }
    @Override
    public R deleteUser(Integer id) {
        // 1. 检查用户是否存在
        User user = userMapper.selectById(id);
        if (ObjectUtil.isNull(user)) {
            return R.error("用户不存在");
        }
        // 2. 删除关联的教师记录
        QueryWrapper<Teacher> teacherWrapper = new QueryWrapper<>();
        teacherWrapper.eq("user_id", id);
        teacherMapper.delete(teacherWrapper);
        // 3. 删除用户记录
        int rows = userMapper.deleteById(id);
        return rows > 0 ? R.ok("删除成功") : R.error("删除失败");
    }





}
