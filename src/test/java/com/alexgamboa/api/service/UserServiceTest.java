package com.alexgamboa.api.service;

import com.alexgamboa.api.dto.UserRequest;
import com.alexgamboa.api.dto.UserResponse;
import com.alexgamboa.api.model.User;
import com.alexgamboa.api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("Should create user successfully")
    void testCreateUser_success() {
        UserRequest request = new UserRequest("Alex Gamboa", "alex@email.com", "senha123");

        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.create(request);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Alex Gamboa");
        assertThat(response.email()).isEqualTo("alex@email.com");
        assertThat(response.role()).isEqualTo("USER");

        verify(passwordEncoder, times(1)).encode("senha123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should find user by ID successfully")
    void testFindById_success() {
        User user = User.builder()
                .id(1L)
                .name("Alex Gamboa")
                .email("alex@email.com")
                .password("hashed")
                .role("USER")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.findById(1L);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Alex Gamboa");
        assertThat(response.email()).isEqualTo("alex@email.com");
    }

    @Test
    @DisplayName("Should throw RuntimeException when user not found by ID")
    void testFindById_notFound_throwsException() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");
    }

    @Test
    @DisplayName("Should delete user successfully")
    void testDeleteUser_success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.delete(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw RuntimeException when deleting non-existent user")
    void testDeleteUser_notFound_throwsException() {
        when(userRepository.existsById(anyLong())).thenReturn(false);

        assertThatThrownBy(() -> userService.delete(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should return list of all users")
    void testFindAll_success() {
        List<User> users = List.of(
                User.builder().id(1L).name("Alex").email("alex@email.com").password("h").role("USER").build(),
                User.builder().id(2L).name("Maria").email("maria@email.com").password("h").role("USER").build()
        );

        when(userRepository.findAll()).thenReturn(users);

        List<UserResponse> responses = userService.findAll();

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).name()).isEqualTo("Alex");
        assertThat(responses.get(1).name()).isEqualTo("Maria");
    }
}
