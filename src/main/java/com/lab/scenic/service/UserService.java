package com.lab.scenic.service;

import com.lab.scenic.dao.UserDao;
import com.lab.scenic.entity.User;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.PasswordUtil;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.http.HttpServletRequest;

/** 用户业务：注册、登录、账号合法性校验 */
public class UserService {

    private final UserDao userDao = new UserDao();

    public void register(HttpServletRequest req) {
        String username = ValidationUtil.str(req, "username", 50, true);
        String password = ValidationUtil.str(req, "password", 64, true);
        String confirm = ValidationUtil.str(req, "confirm", 64, true);
        String realName = ValidationUtil.str(req, "realName", 50, true);
        String phone = ValidationUtil.phone(ValidationUtil.str(req, "phone", 20, true));

        if (!username.matches("[A-Za-z0-9_]{4,30}")) {
            throw new BizException("账号需为 4-30 位字母、数字或下划线");
        }
        if (password.length() < 6) {
            throw new BizException("密码长度不能少于 6 位");
        }
        if (!password.equals(confirm)) {
            throw new BizException("两次输入的密码不一致");
        }
        if (userDao.existsUsername(username)) {
            throw new BizException("账号已存在，请更换");
        }
        // 每个用户使用独立随机盐，即使密码相同哈希值也不同，防止彩虹表攻击
        String salt = PasswordUtil.generateSalt();
        User user = new User();
        user.setUsername(username);
        user.setSalt(salt);
        user.setPasswordHash(PasswordUtil.hash(salt, password));
        user.setRealName(realName);
        user.setPhone(phone);
        userDao.insert(user);
    }

    public User login(HttpServletRequest req) {
        String username = ValidationUtil.str(req, "username", 50, true);
        String password = ValidationUtil.str(req, "password", 64, true);
        User user = userDao.findByUsername(username);
        if (user == null || user.getStatus() != 1) {
            throw new BizException("账号不存在或已被禁用");
        }
        if (!PasswordUtil.verify(user.getSalt(), password, user.getPasswordHash())) {
            throw new BizException("密码错误");
        }
        return user;
    }

    public User findById(int id) {
        return userDao.findById(id);
    }
}
