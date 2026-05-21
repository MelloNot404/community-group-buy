package com.example.groupbuy.controller.front;

import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.User;
import com.example.groupbuy.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/front/user")
public class FrontUserController {
    public static final String FRONT_USER_SESSION_KEY = "frontUser";
    private static final String REGISTER_CAPTCHA_SESSION_KEY = "registerCaptcha";
    private static final String CAPTCHA_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int COUPON_STATUS_NOT_RECEIVED = 0;
    private static final int COUPON_STATUS_UNUSED = 1;
    private static final int COUPON_STATUS_USED = 2;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserService userService;

    public FrontUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/captcha")
    public void captcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String code = buildCaptchaCode();
        request.getSession().setAttribute(REGISTER_CAPTCHA_SESSION_KEY, code);

        BufferedImage image = new BufferedImage(120, 42, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(245, 249, 246));
            graphics.fillRect(0, 0, 120, 42);
            graphics.setColor(new Color(47, 133, 90));
            graphics.setFont(new Font("Arial", Font.BOLD, 24));
            graphics.drawString(code, 18, 29);

            for (int i = 0; i < 8; i++) {
                graphics.setColor(new Color(120 + RANDOM.nextInt(90), 150 + RANDOM.nextInt(70), 130 + RANDOM.nextInt(80)));
                int x1 = RANDOM.nextInt(120);
                int y1 = RANDOM.nextInt(42);
                int x2 = RANDOM.nextInt(120);
                int y2 = RANDOM.nextInt(42);
                graphics.drawLine(x1, y1, x2, y2);
            }
        } finally {
            graphics.dispose();
        }

        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        ImageIO.write(image, "png", response.getOutputStream());
    }

    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> data, HttpServletRequest request) {
        String username = trimToEmpty(data.get("username"));
        String password = trimToEmpty(data.get("password"));
        String realName = trimToEmpty(data.get("realName"));
        String phone = trimToEmpty(data.get("phone"));
        String captcha = trimToEmpty(data.get("captcha"));

        Result validateResult = validateRegisterData(username, password, realName, phone);
        if (validateResult != null) {
            return validateResult;
        }
        if (!validateCaptcha(request, captcha)) {
            return Result.error().msg("验证码不正确");
        }
        if (userService.findByUsername(username) != null) {
            return Result.error().msg("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(0);
        user.setStatus(1);
        user.setCouponStatus(COUPON_STATUS_NOT_RECEIVED);
        userService.save(user);
        request.getSession().removeAttribute(REGISTER_CAPTCHA_SESSION_KEY);

        return Result.success().msg("注册成功，请登录");
    }

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> data, HttpServletRequest request) {
        String username = trimToEmpty(data.get("username"));
        String password = trimToEmpty(data.get("password"));
        if (username.isEmpty()) {
            return Result.error().msg("用户名不能为空");
        }
        if (password.isEmpty()) {
            return Result.error().msg("密码不能为空");
        }

        User user = userService.findByUsernameAndPassword(username, password);
        if (user == null) {
            return Result.error().msg("用户名或密码错误");
        }
        if (!Integer.valueOf(0).equals(user.getRole())) {
            return Result.error().msg("请使用普通用户账号登录前台");
        }
        if (Integer.valueOf(0).equals(user.getStatus())) {
            return Result.error().msg("账号已被禁用");
        }
        if (user.getCouponStatus() == null) {
            user.setCouponStatus(COUPON_STATUS_NOT_RECEIVED);
        }

        request.getSession().setAttribute(FRONT_USER_SESSION_KEY, user);
        return Result.success().msg("登录成功").data("user", frontUserData(user));
    }

    @GetMapping("/logout")
    public Result logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(FRONT_USER_SESSION_KEY);
        }
        return Result.success().msg("退出成功");
    }

    @GetMapping("/current")
    public Result current(HttpServletRequest request) {
        User user = getCurrentFrontUser(request);
        if (user == null) {
            return Result.error().msg("未登录");
        }
        return Result.success().data("user", frontUserData(user));
    }

    @PostMapping("/profile")
    public Result updateProfile(@RequestBody Map<String, String> data, HttpServletRequest request) {
        User currentUser = getCurrentFrontUser(request);
        if (currentUser == null || currentUser.getId() == null) {
            return Result.error().msg("请先登录");
        }

        String realName = trimToEmpty(data.get("realName"));
        String phone = trimToEmpty(data.get("phone"));
        String address = trimToEmpty(data.get("address"));
        Result validateResult = validateProfileData(realName, phone, address);
        if (validateResult != null) {
            return validateResult;
        }

        User updateUser = new User();
        updateUser.setId(currentUser.getId());
        updateUser.setRealName(realName);
        updateUser.setPhone(phone);
        updateUser.setAddress(address);
        userService.updateById(updateUser);

        currentUser.setRealName(realName);
        currentUser.setPhone(phone);
        currentUser.setAddress(address);
        request.getSession().setAttribute(FRONT_USER_SESSION_KEY, currentUser);
        return Result.success().msg("保存成功").data("user", frontUserData(currentUser));
    }

    @GetMapping("/coupons")
    public Result coupons(HttpServletRequest request) {
        User user = getCurrentFrontUser(request);
        if (user == null || user.getId() == null) {
            return Result.error().msg("请先登录");
        }
        return Result.success().data("coupons", buildCouponList(user));
    }

    @PostMapping("/coupons/receive")
    public Result receiveCoupon(HttpServletRequest request) {
        User user = getCurrentFrontUser(request);
        if (user == null || user.getId() == null) {
            return Result.error().msg("请先登录");
        }
        int status = user.getCouponStatus() == null ? COUPON_STATUS_NOT_RECEIVED : user.getCouponStatus();
        if (status != COUPON_STATUS_NOT_RECEIVED) {
            return Result.error().msg("优惠券已领取");
        }

        LocalDateTime now = LocalDateTime.now();
        User updateUser = new User();
        updateUser.setId(user.getId());
        updateUser.setCouponStatus(COUPON_STATUS_UNUSED);
        updateUser.setCouponReceiveTime(now);
        userService.updateById(updateUser);

        user.setCouponStatus(COUPON_STATUS_UNUSED);
        user.setCouponReceiveTime(now);
        request.getSession().setAttribute(FRONT_USER_SESSION_KEY, user);
        return Result.success().msg("领取成功").data("coupons", buildCouponList(user));
    }

    private Result validateRegisterData(String username, String password, String realName, String phone) {
        if (username.isEmpty()) {
            return Result.error().msg("用户名不能为空");
        }
        if (username.length() < 3 || username.length() > 20) {
            return Result.error().msg("用户名长度需在3-20位之间");
        }
        if (password.isEmpty()) {
            return Result.error().msg("密码不能为空");
        }
        if (password.length() < 6 || password.length() > 20) {
            return Result.error().msg("密码长度需在6-20位之间");
        }
        if (realName.isEmpty()) {
            return Result.error().msg("姓名不能为空");
        }
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error().msg("手机号格式不正确");
        }
        return null;
    }

    private Result validateProfileData(String realName, String phone, String address) {
        if (realName.isEmpty()) {
            return Result.error().msg("姓名不能为空");
        }
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error().msg("手机号格式不正确");
        }
        if (address.isEmpty()) {
            return Result.error().msg("收货地址不能为空");
        }
        if (address.length() > 120) {
            return Result.error().msg("收货地址不能超过120个字");
        }
        return null;
    }

    private boolean validateCaptcha(HttpServletRequest request, String captcha) {
        HttpSession session = request.getSession(false);
        if (session == null || captcha.isEmpty()) {
            return false;
        }
        Object expected = session.getAttribute(REGISTER_CAPTCHA_SESSION_KEY);
        return expected instanceof String code && code.equalsIgnoreCase(captcha);
    }

    private String buildCaptchaCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            code.append(CAPTCHA_CHARS.charAt(RANDOM.nextInt(CAPTCHA_CHARS.length())));
        }
        return code.toString();
    }

    private User getFrontUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(FRONT_USER_SESSION_KEY);
        return user instanceof User frontUser ? frontUser : null;
    }

    private User getCurrentFrontUser(HttpServletRequest request) {
        User frontUser = getFrontUser(request);
        if (frontUser == null || frontUser.getId() == null) {
            return frontUser;
        }
        User latestUser = userService.getById(frontUser.getId());
        if (latestUser != null) {
            if (latestUser.getCouponStatus() == null) {
                latestUser.setCouponStatus(COUPON_STATUS_NOT_RECEIVED);
            }
            request.getSession().setAttribute(FRONT_USER_SESSION_KEY, latestUser);
            return latestUser;
        }
        if (frontUser.getCouponStatus() == null) {
            frontUser.setCouponStatus(COUPON_STATUS_NOT_RECEIVED);
        }
        return frontUser;
    }

    private Map<String, Object> frontUserData(User user) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName() == null ? "" : user.getRealName());
        data.put("phone", user.getPhone() == null ? "" : user.getPhone());
        data.put("address", user.getAddress() == null ? "" : user.getAddress());
        data.put("couponStatus", user.getCouponStatus() == null ? COUPON_STATUS_NOT_RECEIVED : user.getCouponStatus());
        return data;
    }

    private List<Map<String, Object>> buildCouponList(User user) {
        int status = user.getCouponStatus() == null ? COUPON_STATUS_NOT_RECEIVED : user.getCouponStatus();
        if (status == COUPON_STATUS_NOT_RECEIVED) {
            return List.of();
        }
        Map<String, Object> coupon = new LinkedHashMap<>();
        coupon.put("code", "NEW100_MINUS20");
        coupon.put("name", "满100减20");
        coupon.put("thresholdAmount", 100);
        coupon.put("discountAmount", 20);
        coupon.put("status", status);
        coupon.put("statusText", status == COUPON_STATUS_UNUSED ? "未使用" : "已使用");
        coupon.put("receivedAt", user.getCouponReceiveTime());
        coupon.put("usedAt", user.getCouponUseTime());
        return List.of(coupon);
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
