package com.lab.user;

import com.lab.auth.JwtUtil;
import com.lab.common.BizException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/** Service：业务逻辑层。Controller 只管 HTTP，Repository 只管数据库，规则写在这里。 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public User register(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new BizException(1001, "用户名已存在");
        }
        User u = new User();
        u.username = username;
        u.passwordHash = encoder.encode(password); // 数据库只存哈希，不存明文
        return userRepository.save(u);
    }

    public String login(String username, String password) {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new BizException(1002, "用户名或密码错误"));
        if (!encoder.matches(password, u.passwordHash)) {
            throw new BizException(1002, "用户名或密码错误");
        }
        return jwtUtil.issue(u.id, u.username);
    }

    public User get(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new BizException(404, "用户不存在"));
    }
}
