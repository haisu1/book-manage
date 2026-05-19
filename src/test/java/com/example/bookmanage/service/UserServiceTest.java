package com.example.bookmanage.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.bookmanage.dto.RegisterDTO;
import com.example.bookmanage.entity.Role;
import com.example.bookmanage.entity.User;
import com.example.bookmanage.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("$2a$10$encodedPassword");
        testUser.setNickname("测试用户");
        testUser.setRole(Role.READER);
        testUser.setStatus(1);
        testUser.setCreateTime(LocalDateTime.now());
        testUser.setUpdateTime(LocalDateTime.now());
        testUser.setDeleted(0);
    }

    @Test
    void loadUserByUsername_UserExists_ReturnsUserDetails() {
        when(userMapper.selectOne(any(QueryWrapper.class))).thenReturn(testUser);

        UserDetails result = userService.loadUserByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertTrue(result.isEnabled());
        verify(userMapper).selectOne(any(QueryWrapper.class));
    }

    @Test
    void loadUserByUsername_UserNotFound_ThrowsException() {
        when(userMapper.selectOne(any(QueryWrapper.class))).thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername("nonexistent");
        });
    }

    @Test
    void register_NewUser_Success() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("password123");
        registerDTO.setNickname("新用户");
        registerDTO.setEmail("new@example.com");
        registerDTO.setPhone("13800000000");

        when(userMapper.selectOne(any(QueryWrapper.class))).thenReturn(null);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encodedPassword");
        when(userMapper.insert(any(User.class))).thenReturn(1);

        User result = userService.register(registerDTO);

        assertNotNull(result);
        assertEquals("newuser", result.getUsername());
        assertEquals("新用户", result.getNickname());
        assertEquals(Role.READER, result.getRole());
        assertEquals(1, result.getStatus());
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void register_UsernameExists_ThrowsException() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("existing");
        registerDTO.setPassword("password123");

        when(userMapper.selectOne(any(QueryWrapper.class))).thenReturn(testUser);

        assertThrows(RuntimeException.class, () -> {
            userService.register(registerDTO);
        });
    }

    @Test
    void updateUserStatus_UserExists_Success() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        boolean result = userService.updateUserStatus(1L, 0);

        assertTrue(result);
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    void updateUserStatus_UserNotFound_ThrowsException() {
        when(userMapper.selectById(999L)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            userService.updateUserStatus(999L, 0);
        });
    }
}
