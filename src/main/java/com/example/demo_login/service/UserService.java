package com.example.demo_login.service;

import com.example.demo_login.dto.Dto;
import com.example.demo_login.model.User;
import com.example.demo_login.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Service quản lý toàn bộ nghiệp vụ liên quan đến User.
 * Bao gồm Đăng nhập, CRUD, và các tiện ích bảo mật.
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private DefaultUserSeeder defaultUserSeeder;

    // Quản lý Entity để can thiệp sâu vào SQL (VD: reset auto-increment)
    @PersistenceContext
    private EntityManager entityManager;

    // Lấy số lần đăng nhập sai tối đa từ file config, mặc định là 5
    @Value("${max_login_fail:5}")
    private int maxLoginFail;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Xử lý xác thực đăng nhập.
     * Kiểm tra trạng thái tài khoản, băm mật khẩu, xử lý đếm số lần sai và khóa tài
     * khoản.
     */
    public Dto.LoginResponse login(String username, String password) {
        Optional<User> opt = userRepository.findByUsername(username);

        if (opt.isEmpty()) {
            return new Dto.LoginResponse(false, "Username khong ton tai");
        }

        User user = opt.get();

        // Chặn nếu tài khoản đang bị khóa
        if (user.getStatus() == User.UserStatus.TEMP_LOCK) {
            return new Dto.LoginResponse(false, "Tai khoan dang bi khoa tam thoi. Vui long lien he Admin");
        }

        // Chặn nếu tài khoản đã bị xóa
        if (user.getStatus() == User.UserStatus.DELETED) {
            return new Dto.LoginResponse(false, "Tai khoan khong con hoat dong");
        }

        // Băm mật khẩu người dùng nhập vào để so sánh
        String hashedInput = hashPassword(password);

        // Trường hợp nhập SAI mật khẩu
        if (!user.getPassword().equals(hashedInput)) {
            user.setCounterLogin(user.getCounterLogin() + 1);
            user.setUpdatedDate(LocalDateTime.now());

            // Nếu sai quá số lần quy định -> Khóa tài khoản
            if (user.getCounterLogin() >= maxLoginFail) {
                user.setStatus(User.UserStatus.TEMP_LOCK);
                userRepository.save(user);
                return new Dto.LoginResponse(false,
                        "Sai mat khau qua " + maxLoginFail + " lan. Tai khoan bi tam khoa");
            }

            userRepository.save(user);
            int remaining = maxLoginFail - user.getCounterLogin();
            return new Dto.LoginResponse(false, "Sai mat khau. Con " + remaining + " lan thu");
        }

        // Trường hợp ĐÚNG mật khẩu: Reset đếm sai và cập nhật giờ login
        user.setCounterLogin(0);
        user.setLastLoginDate(LocalDateTime.now());
        user.setUpdatedDate(LocalDateTime.now());
        userRepository.save(user);

        return new Dto.LoginResponse(true, "Dang nhap thanh cong", toRoleResponse(user.getRole()), user.getUsername());
    }

    /**
     * Lấy danh sách tất cả tải khoản.
     * Bỏ qua những tài khoản đã bị xóa (DELETED).
     */
    public List<Dto.UserResponse> getAllUsers() {
        List<Dto.UserResponse> result = new ArrayList<>();
        for (User u : userRepository.findAll()) {
            if (u.getStatus() != User.UserStatus.DELETED) {
                result.add(toResponse(u));
            }
        }
        return result;
    }

    /**
     * Lấy thông tin chi tiết một tài khoản bằng ID
     */
    public Dto.UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toResponse)
                .orElse(null);
    }

    /**
     * Tạo mới tài khoản (dành cho Admin).
     * Sẽ sinh mật khẩu ngẫu nhiên và gửi về email.
     */
    @Transactional
    public Dto.CreateUserResponse addUser(Dto.CreateUserRequest req) {
        // Kiểm tra trùng username
        if (userRepository.existsByUsername(req.getUsername())) {
            return new Dto.CreateUserResponse(false, "Username da ton tai", false, null, req.getEmail(),
                    req.getUsername());
        }

        // Kiểm tra trùng email
        if (userRepository.existsByEmail(req.getEmail())) {
            return new Dto.CreateUserResponse(false, "Email da ton tai", false, null, req.getEmail(),
                    req.getUsername());
        }

        // Sinh pass tự động và băm pass trước khi lưu
        String rawPassword = generatePassword();
        User user = new User();
        user.setEmail(req.getEmail());
        user.setUsername(req.getUsername());
        user.setPassword(hashPassword(rawPassword));
        try {
            user.setRole(parseRole(req.getRole()));
        } catch (Exception ex) {
            return new Dto.CreateUserResponse(false, "Role khong hop le. Chi chap nhan ADMIN/USER/REPORT",
                    false, null, req.getEmail(), req.getUsername());
        }
        user.setStatus(User.UserStatus.ACT);
        user.setCounterLogin(0);
        user.setCreatedDate(LocalDateTime.now());
        user.setUpdatedDate(LocalDateTime.now());

        userRepository.saveAndFlush(user);

        // Gửi email mật khẩu cho người dùng mới
        boolean emailSent = emailService.sendNewAccountPassword(req.getEmail(), req.getUsername(), rawPassword);
        if (emailSent) {
            return new Dto.CreateUserResponse(
                    true,
                    "Tao tai khoan thanh cong. Mat khau da gui ve email: " + req.getEmail(),
                    true,
                    null,
                    req.getEmail(),
                    req.getUsername());
        }

        // Trường hợp lỗi gửi email
        return new Dto.CreateUserResponse(
                true,
                "Tao tai khoan thanh cong. Khong gui duoc email, mat khau tam: " + rawPassword,
                false,
                rawPassword,
                req.getEmail(),
                req.getUsername());
    }

    /**
     * Chỉnh sửa thông tin tài khoản (quyền, status, email).
     * Ngoài ra quản trị viên có thể reset số lần đăng nhập lỗi (isResetCounter).
     */
    public Map<String, String> editUser(Long id, Dto.EditUserRequest req) {
        Map<String, String> result = new HashMap<>();
        Optional<User> opt = userRepository.findById(id);

        if (opt.isEmpty()) {
            result.put("success", "false");
            result.put("message", "Khong tim thay user");
            return result;
        }

        User user = opt.get();

        if (req.getEmail() != null && !req.getEmail().isEmpty()) {
            user.setEmail(req.getEmail());
        }
        if (req.getRole() != null && !req.getRole().isEmpty()) {
            try {
                user.setRole(parseRole(req.getRole()));
            } catch (Exception ex) {
                result.put("success", "false");
                result.put("message", "Role khong hop le. Chi chap nhan ADMIN/USER/REPORT");
                return result;
            }
        }
        if (req.getStatus() != null && !req.getStatus().isEmpty()) {
            try {
                user.setStatus(User.UserStatus.valueOf(req.getStatus().toUpperCase()));
            } catch (Exception ex) {
                result.put("success", "false");
                result.put("message", "Status khong hop le. Chi chap nhan ACT/TEMP_LOCK/DELETED");
                return result;
            }
        }
        // Giúp mở tài khoản khi đang đếm sai dở
        if (req.isResetCounter()) {
            user.setCounterLogin(0);
        }

        user.setUpdatedDate(LocalDateTime.now());
        userRepository.save(user);

        result.put("success", "true");
        result.put("message", "Cap nhat tai khoan thanh cong");
        return result;
    }

    /**
     * Xóa mềm (Soft delete). Chuyển trạng thái sang DELETED thay vì xóa record.
     */
    public Map<String, String> deleteUser(Long id) {
        Map<String, String> result = new HashMap<>();
        Optional<User> opt = userRepository.findById(id);

        if (opt.isEmpty()) {
            result.put("success", "false");
            result.put("message", "Khong tim thay user");
            return result;
        }

        User user = opt.get();
        user.setStatus(User.UserStatus.DELETED);
        user.setUpdatedDate(LocalDateTime.now());
        userRepository.save(user);

        result.put("success", "true");
        result.put("message", "Da xoa tai khoan");
        return result;
    }

    /**
     * Mở khóa thủ công cho tài khoản đang bị TEMP_LOCK
     */
    public Map<String, String> unlockUser(Long id) {
        Map<String, String> result = new HashMap<>();
        Optional<User> opt = userRepository.findById(id);

        if (opt.isEmpty()) {
            result.put("success", "false");
            result.put("message", "Khong tim thay user");
            return result;
        }

        User user = opt.get();
        user.setStatus(User.UserStatus.ACT);
        user.setCounterLogin(0);
        user.setUpdatedDate(LocalDateTime.now());
        userRepository.save(user);

        result.put("success", "true");
        result.put("message", "Da mo khoa tai khoan");
        return result;
    }

    /**
     * Xóa sạch Database và tạo lại 3 tài khoản mặc định.
     */
    @Transactional
    public Map<String, String> resetDatabase() {
        userRepository.deleteAllInBatch();
        // Lệnh SQL nguyên thủy chặn reset ID vì JPA không support sẵn
        entityManager.createNativeQuery("ALTER TABLE users ALTER COLUMN id RESTART WITH 1").executeUpdate();
        defaultUserSeeder.seedDefaults(userRepository);

        Map<String, String> result = new HashMap<>();
        result.put("success", "true");
        result.put("message", "Da reset database ve 3 tai khoan mac dinh");
        return result;
    }

    /**
     * Helper: Thuật toán tự phát sinh mật khẩu dài 12 ký tự,
     * bắt buộc bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.
     */
    private String generatePassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%&*!";
        StringBuilder sb = new StringBuilder(12);
        // Đảm bảo đủ các thành phần cơ bản
        sb.append(randomChar("ABCDEFGHIJKLMNOPQRSTUVWXYZ"));
        sb.append(randomChar("abcdefghijklmnopqrstuvwxyz"));
        sb.append(randomChar("0123456789"));
        sb.append(randomChar("@#$%&*!"));
        // Random tiếp cho đủ 12 ký tự
        for (int i = 4; i < 12; i++) {
            sb.append(chars.charAt(SECURE_RANDOM.nextInt(chars.length())));
        }

        // Trộn ngẫu nhiên vị trí các ký tự trong mật khẩu
        List<Character> passwordChars = new ArrayList<>();
        for (int i = 0; i < sb.length(); i++) {
            passwordChars.add(sb.charAt(i));
        }
        Collections.shuffle(passwordChars, SECURE_RANDOM);

        StringBuilder shuffled = new StringBuilder(passwordChars.size());
        for (Character c : passwordChars) {
            shuffled.append(c);
        }
        return shuffled.toString();
    }

    private char randomChar(String chars) {
        return chars.charAt(SECURE_RANDOM.nextInt(chars.length()));
    }

    /**
     * Helper: Mã hóa mật khẩu bằng thuật toán SHA-256.
     * Trả về chuỗi định dạng Hexadecimal.
     */
    private String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b)); // Chuyển đổi byte sang Hex
            }
            return sb.toString();
        } catch (Exception e) {
            return plain;
        }
    }

    /**
     * Helper: Chuyển đổi User entity sang UserResponse DTO.
     * Để gửi dữ liệu an toàn cho frontend, không kèm mật khẩu.
     */
    private Dto.UserResponse toResponse(User u) {
        Dto.UserResponse res = new Dto.UserResponse();
        res.setId(u.getId());
        res.setEmail(u.getEmail());
        res.setUsername(u.getUsername());
        res.setStatus(u.getStatus().name());
        res.setRole(toRoleResponse(u.getRole()));
        res.setCounterLogin(u.getCounterLogin());
        res.setLastLoginDate(u.getLastLoginDate() != null ? u.getLastLoginDate().format(FMT) : null);
        res.setCreatedDate(u.getCreatedDate() != null ? u.getCreatedDate().format(FMT) : null);
        res.setUpdatedDate(u.getUpdatedDate() != null ? u.getUpdatedDate().format(FMT) : null);
        return res;
    }

    /**
     * Helper: Fix khác biệt quy ước tên Role giữa FrontEnd (REPORT) và Database
     * (VIEWER).
     */
    private User.UserRole parseRole(String rawRole) {
        String normalized = rawRole == null ? "" : rawRole.trim().toUpperCase();
        if ("REPORT".equals(normalized)) {
            return User.UserRole.VIEWER;
        }
        return User.UserRole.valueOf(normalized);
    }

    /**
     * Helper: Fix khác biệt quy ước tên Role giữa FrontEnd (REPORT) và Database
     * (VIEWER) để trả về client.
     */
    private String toRoleResponse(User.UserRole role) {
        if (role == User.UserRole.VIEWER) {
            return "REPORT";
        }
        return role.name();
    }
}
