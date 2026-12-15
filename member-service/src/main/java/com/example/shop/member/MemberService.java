package com.example.shop.member;

import com.example.shop.common.BusinessException;
import com.example.shop.common.NotFoundException;
import com.example.shop.common.UnauthorizedException;
import com.example.shop.member.client.OrderClient;
import com.example.shop.member.client.OrderSummary;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final OrderClient orderClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public MemberResponse join(MemberRequest req) {
        if (memberRepository.existsByEmail(req.email())) {
            throw new BusinessException("이미 가입한 이메일입니다");
        }
        Member member = Member.of(req.email(), passwordEncoder.encode(req.password()), req.name());
        return MemberResponse.from(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Member member = memberRepository.findByEmail(req.email())
                .orElseThrow(() -> new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다"));
        if (!passwordEncoder.matches(req.password(), member.getPassword())) {
            throw new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다");
        }
        return new LoginResponse(jwtProvider.issue(member));
    }

    @Transactional(readOnly = true)
    public MemberResponse get(Long id) {
        return memberRepository.findById(id)
                .map(MemberResponse::from)
                .orElseThrow(() -> new NotFoundException("회원이 없습니다"));
    }

    public List<OrderSummary> orders(Long id) {
        return orderClient.findByMember(id);
    }
}
