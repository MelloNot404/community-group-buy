package com.example.groupbuy.controller.front;

import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.User;
import com.example.groupbuy.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FrontUserControllerTest {

    @Test
    void registerCreatesEnabledNormalUserWhenCaptchaIsCorrect() {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);
        when(userService.findByUsername("newuser")).thenReturn(null);
        when(userService.save(any(User.class))).thenReturn(true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("registerCaptcha", "A7K2");
        Result result = controller.register(Map.of(
                "username", "newuser",
                "password", "123456",
                "realName", "Test User",
                "phone", "13900001111",
                "captcha", "a7k2"
        ), request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).save(captor.capture());
        User saved = captor.getValue();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(saved.getUsername()).isEqualTo("newuser");
        assertThat(saved.getPassword()).isEqualTo("123456");
        assertThat(saved.getRealName()).isEqualTo("Test User");
        assertThat(saved.getPhone()).isEqualTo("13900001111");
        assertThat(saved.getRole()).isZero();
        assertThat(saved.getStatus()).isEqualTo(1);
        assertThat(request.getSession().getAttribute("registerCaptcha")).isNull();
    }

    @Test
    void registerRejectsWrongCaptcha() {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("registerCaptcha", "X3P9");

        Result result = controller.register(Map.of(
                "username", "newuser",
                "password", "123456",
                "realName", "Test User",
                "phone", "13900001111",
                "captcha", "X3P0"
        ), request);

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMsg()).contains("验证码");
        verify(userService, never()).save(any(User.class));
    }

    @Test
    void captchaStoresCodeInSessionAndWritesPng() throws IOException {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.captcha(request, response);

        Object code = request.getSession().getAttribute("registerCaptcha");
        assertThat(code).isInstanceOf(String.class);
        assertThat((String) code).hasSize(4);
        assertThat(response.getContentType()).isEqualTo("image/png");
        assertThat(response.getContentAsByteArray()).isNotEmpty();
    }

    @Test
    void loginStoresNormalUserInSession() {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);
        User user = new User();
        user.setId(2);
        user.setUsername("user01");
        user.setRole(0);
        user.setStatus(1);
        when(userService.findByUsernameAndPassword("user01", "123456")).thenReturn(user);

        MockHttpServletRequest request = new MockHttpServletRequest();
        Result result = controller.login(Map.of("username", "user01", "password", "123456"), request);

        HttpSession session = request.getSession(false);
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(session).isNotNull();
        assertThat(session.getAttribute("frontUser")).isSameAs(user);
    }

    @Test
    void loginRejectsAdminAccount() {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);
        User admin = new User();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setRole(1);
        admin.setStatus(1);
        when(userService.findByUsernameAndPassword("admin", "123456")).thenReturn(admin);

        MockHttpServletRequest request = new MockHttpServletRequest();
        Result result = controller.login(Map.of("username", "admin", "password", "123456"), request);

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(request.getSession(false)).isNull();
    }

    @Test
    void currentReturnsDefaultReceiverInfo() {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);

        User user = new User();
        user.setId(2);
        user.setUsername("user01");
        user.setRealName("张三");
        user.setPhone("13900001111");
        user.setAddress("幸福社区1号楼");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("frontUser", user);

        Result result = controller.current(request);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData().get("user")).asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
                .containsEntry("realName", "张三")
                .containsEntry("phone", "13900001111")
                .containsEntry("address", "幸福社区1号楼");
    }

    @Test
    void updateProfilePersistsDefaultReceiverInfoAndRefreshesSession() {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);
        when(userService.updateById(any(User.class))).thenReturn(true);

        User user = new User();
        user.setId(2);
        user.setUsername("user01");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("frontUser", user);

        Map<String, String> form = new LinkedHashMap<>();
        form.put("realName", "李四");
        form.put("phone", "13800002222");
        form.put("address", "阳光社区2单元");

        Result result = controller.updateProfile(form, request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).updateById(captor.capture());
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(captor.getValue().getId()).isEqualTo(2);
        assertThat(captor.getValue().getRealName()).isEqualTo("李四");
        assertThat(captor.getValue().getPhone()).isEqualTo("13800002222");
        assertThat(captor.getValue().getAddress()).isEqualTo("阳光社区2单元");
        assertThat(((User) request.getSession().getAttribute("frontUser")).getAddress()).isEqualTo("阳光社区2单元");
    }

    @Test
    void receiveCouponMarksCouponAsReceivedOnlyOnce() {
        UserService userService = mock(UserService.class);
        FrontUserController controller = new FrontUserController(userService);
        when(userService.updateById(any(User.class))).thenReturn(true);

        User user = new User();
        user.setId(2);
        user.setUsername("user01");
        user.setCouponStatus(0);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("frontUser", user);

        Result first = controller.receiveCoupon(request);
        Result second = controller.receiveCoupon(request);

        assertThat(first.getCode()).isEqualTo(200);
        assertThat(second.getCode()).isEqualTo(500);
        verify(userService).updateById(any(User.class));
        assertThat(((User) request.getSession().getAttribute("frontUser")).getCouponStatus()).isEqualTo(1);
    }
}
