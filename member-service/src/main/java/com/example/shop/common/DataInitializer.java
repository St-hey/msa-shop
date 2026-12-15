package com.example.shop.common;

import com.example.shop.member.Grade;
import com.example.shop.member.Member;
import com.example.shop.member.MemberRepository;
import com.example.shop.member.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (memberRepository.count() == 0) {
            memberRepository.save(Member.of("user@example.com", passwordEncoder.encode("password1234"), "홍길동"));
        }
        for (Member member : memberRepository.findAll()) {
            boolean changed = false;
            if (member.getRole() == null) {
                member.changeRole(Role.USER);
                changed = true;
            }
            if (member.getGrade() == null) {
                member.changeGrade(Grade.BASIC);
                changed = true;
            }
            if (changed) {
                memberRepository.save(member);
            }
        }
        addIfAbsent("admin@example.com", "admin1234", "관리자", Role.ADMIN, Grade.BASIC);
        addIfAbsent("seller@example.com", "seller1234", "김판매", Role.SELLER, Grade.BASIC);
        addIfAbsent("vip@example.com", "vip12345", "이우수", Role.USER, Grade.VIP);
    }

    private void addIfAbsent(String email, String password, String name, Role role, Grade grade) {
        if (!memberRepository.existsByEmail(email)) {
            memberRepository.save(Member.of(email, passwordEncoder.encode(password), name, role, grade));
        }
    }
}
