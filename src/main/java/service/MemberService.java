package service;

import dto.MemberDTO;
import entity.Member;
import repository.MemberRepository;

import java.sql.SQLException;
import java.util.List;

public class MemberService {

    private final MemberRepository memberRepository = new MemberRepository();

    public void registerMember(MemberDTO dto) throws SQLException {
        validate(dto);
        if (memberRepository.exists(dto.getId().trim())) {
            throw new IllegalArgumentException("Member ID " + dto.getId().trim() + " already exists");
        }
        memberRepository.save(toEntity(dto));
    }

    public void updateMember(MemberDTO dto) throws SQLException {
        validate(dto);
        memberRepository.update(toEntity(dto));
    }

    public void deleteMember(String id) throws SQLException {
        memberRepository.delete(id);
    }

    public List<MemberDTO> getAllMembers() throws SQLException {
        return memberRepository.findAll().stream().map(this::toDto).toList();
    }

    private void validate(MemberDTO dto) {
        if (dto.getId().trim().isEmpty() || dto.getFullName().trim().isEmpty()
                || dto.getEmail().trim().isEmpty() || dto.getPhone().trim().isEmpty()
                || dto.getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Fill in all the fields");
        }
        if (!dto.getEmail().trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Enter a valid email address, for example name@email.com");
        }
        if (!dto.getPhone().trim().matches("^0\\d{9}$")) {
            throw new IllegalArgumentException("Phone number must be 10 digits starting with 0");
        }
    }

    /** DTO -> Entity (going to the database). */
    private Member toEntity(MemberDTO dto) {
        return new Member(dto.getId().trim(), dto.getFullName().trim(), dto.getEmail().trim(),
                dto.getPhone().trim(), dto.getAddress().trim());
    }

    /** Entity -> DTO (coming from the database). */
    private MemberDTO toDto(Member member) {
        return new MemberDTO(member.getId(), member.getFullName(), member.getEmail(),
                member.getPhone(), member.getAddress());
    }
}