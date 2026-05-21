package com.example.groupbuy.controller.admin;

import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.User;
import com.example.groupbuy.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminLoginControllerTest {

    @Test
    void loginStoresEnabledAdminInSession() {
        UserService userService = mock(UserService.class);
        AdminLoginController controller = new AdminLoginController(userService);
        User admin = new User();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setRole(1);
        admin.setStatus(1);
        when(userService.findByUsernameAndPassword("admin", "123456")).thenReturn(admin);

        MockHttpServletRequest request = new MockHttpServletRequest();
        Result result = controller.login(Map.of("username", "admin", "password", "123456"), request);

        HttpSession session = request.getSession(false);
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(session).isNotNull();
        assertThat(session.getAttribute("loginUser")).isSameAs(admin);
    }

    @Test
    void loginRejectsDisabledUser() {
        UserService userService = mock(UserService.class);
        AdminLoginController controller = new AdminLoginController(userService);
        User disabledAdmin = new User();
        disabledAdmin.setUsername("admin");
        disabledAdmin.setRole(1);
        disabledAdmin.setStatus(0);
        when(userService.findByUsernameAndPassword("admin", "123456")).thenReturn(disabledAdmin);

        Result result = controller.login(Map.of("username", "admin", "password", "123456"), new MockHttpServletRequest());

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMsg()).contains("禁用");
    }
}
