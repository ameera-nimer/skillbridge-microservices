package com.skillbridge.user;

import com.skillbridge.user.model.*;
import com.skillbridge.user.repository.UserRepository;
import com.skillbridge.user.util.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Seeds the three personas from Phase 1 (password: 123456). */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    public DataSeeder(UserRepository users) { this.users = users; }
    public void run(String... a) {
        if (users.count() > 0) return;
        add("Mohammad", "mohammad@skillbridge.it", Role.ADMIN, null);
        add("Sara", "sara@skillbridge.it", Role.ADVISOR, "Software Development");
        add("Ahmad", "ahmad@skillbridge.it", Role.TRAINEE, null);
    }
    private void add(String n, String e, Role r, String f) {
        User u = new User(); u.setFullName(n); u.setEmail(e); u.setRole(r); u.setFieldOfExpertise(f);
        u.setPassword(PasswordUtil.hash("123456")); u.setActive(true); users.save(u);
    }
}
