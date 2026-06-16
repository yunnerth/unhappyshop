package com.example.ecommerce.config;

import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 启动时初始化种子数据。
 * 只在数据库为空时执行一次，重启不会覆盖已有数据。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ProductRepository productRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initUsers();
        initProducts();
    }

    private void initUsers() {
        if (userRepository.count() > 0) {
            return; // 已有用户，跳过
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setEmail("admin@example.com");
        admin.setRole("ADMIN");
        userRepository.save(admin);

        User user = new User();
        user.setUsername("user1");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setEmail("user1@example.com");
        user.setRole("USER");
        userRepository.save(user);

        System.out.println("=== 已创建初始用户: admin / user1 (密码: 123456) ===");
    }

    private void initProducts() {
        if (productRepository.count() > 0) {
            return; // 已有商品，跳过
        }

        Object[][] data = {
                {"iPhone 15 Pro", "苹果最新旗舰手机", 8999.00, 100, "1.jpg"},
                {"MacBook Air M2", "轻薄笔记本", 9499.00, 50, "2.jpg"},
                {"AirPods Pro", "无线降噪耳机", 1899.00, 200, "3.jpg"},
                {"iPad Air", "平板电脑", 4799.00, 80, "4.jpg"},
                {"Apple Watch Series 9", "智能手表", 2999.00, 150, "5.jpg"},
                {"华为 Mate 60 Pro", "华为旗舰手机", 6999.00, 120, "6.jpg"},
                {"小米 14", "小米高性能手机", 4299.00, 110, "7.jpg"},
                {"戴尔 XPS 13", "超轻薄笔记本", 7999.00, 40, "8.jpg"},
                {"索尼 WH-1000XM5", "旗舰降噪耳机", 2999.00, 60, "9.jpg"},
                {"任天堂 Switch OLED", "游戏主机", 2599.00, 70, "10.jpg"},
                {"美的智能空调", "节能变频空调", 3999.00, 25, "11.jpg"},
                {"小米扫地机器人", "智能家居清洁", 1999.00, 80, "12.jpg"},
                {"飞利浦电动牙刷", "智能护齿", 499.00, 150, "13.jpg"},
                {"九阳破壁机", "多功能料理机", 899.00, 60, "14.jpg"},
                {"海尔冰箱", "大容量双开门冰箱", 4999.00, 20, "15.jpg"},
                {"格力取暖器", "智能温控取暖器", 699.00, 100, "16.jpg"},
                {"松下电饭煲", "IH加热智能电饭煲", 1299.00, 90, "17.jpg"},
                {"佳能 EOS R8", "全画幅微单相机", 8999.00, 15, "18.jpg"},
                {"大疆 Air 3", "双主摄无人机", 7999.00, 10, "19.jpg"},
        };

        for (Object[] row : data) {
            Product p = new Product();
            p.setName((String) row[0]);
            p.setDescription((String) row[1]);
            p.setPrice(BigDecimal.valueOf((Double) row[2]));
            p.setStock((Integer) row[3]);
            p.setImageUrl((String) row[4]);
            productRepository.save(p);
        }

        System.out.println("=== 已创建初始商品: " + data.length + " 件 ===");
    }
}
