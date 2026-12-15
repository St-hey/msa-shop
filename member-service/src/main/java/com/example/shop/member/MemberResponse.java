package com.example.shop.member;

public record MemberResponse(Long id, String email, String name, Role role, Grade grade) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getName(),
                member.getRole(), member.getGrade());
    }
}
