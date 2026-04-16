package com.fitflow.backend.service;

import com.fitflow.backend.dto.LoginRequest;
import com.fitflow.backend.dto.SignupRequest;
import com.fitflow.backend.entity.AuthProvider;
import com.fitflow.backend.entity.User;
import com.fitflow.backend.exception.CustomException;
import com.fitflow.backend.repository.UserRepository;
import com.fitflow.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public String signup(SignupRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new CustomException("비밀번호가 일치하지 않습니다.");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new CustomException("이미 존재하는 이메일입니다.");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // 🔥 암호화
                .provider(AuthProvider.LOCAL)
                .build();

        userRepository.save(user);

        return "회원가입 성공";
    }

    public String login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException("이메일이 존재하지 않습니다."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) { // 🔥 핵심
            throw new CustomException("비밀번호가 올바르지 않습니다.");
        }

        return jwtUtil.generateToken(user.getEmail());
    }
}
