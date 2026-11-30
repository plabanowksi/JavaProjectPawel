package pd14.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pd14.exception.MemberNotFoundException;
import pd14.model.Loan;
import pd14.model.Member;
import pd14.repository.MemberRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    public void shouldRegisterMember() {
        when(memberRepository.generateId()).thenReturn(11L);

        var result = memberService.register("pawel", "pawel@gmail.com");

        var captor = ArgumentCaptor.forClass(Member.class);

        assertNotNull(result);

        assertThat(result).usingRecursiveComparison().isEqualTo(
            new Member(11L, "pawel", "pawel@gmail.com")
        );

        verify(memberRepository).generateId();
        verify(memberRepository).save(captor.capture());

        assertThat(captor.getValue())
            .usingRecursiveComparison()
            .isEqualTo(new Member(11L, "pawel", "pawel@gmail.com"));
    }

    @Test
    public void shouldFindMemberById() {
        Long memberId = 1L;
        Member expectedMember = new Member(memberId, "pawel", "labanek@gmail.com");
        when(memberRepository.findById(1L)).thenReturn(expectedMember);

        Member result = memberService.findById(memberId);

        assertNotNull(result);
        assertThat(result).usingRecursiveComparison().isEqualTo(expectedMember);
        verify(memberRepository).findById(memberId);
    }

    @Test
    void shouldThrowExceptionWhenMemberNotFound() {
        Long memberId = 12L;

        when(memberRepository.findById(memberId)).thenReturn(null);

        assertThrows(
            MemberNotFoundException.class,
            () -> memberService.findById(memberId)
        );

        verify(memberRepository).findById(memberId);
    }

    @Test
    void shouldReturnMemberActiveLoans() {
        Long memberId = 1L;
        Member member = mock(Member.class);

        List<Loan> loans = List.of(
            mock(Loan.class),
            mock(Loan.class)
        );

        when(memberRepository.findById(memberId))
            .thenReturn(member);
        when(member.getLoans()).thenReturn(loans);

        List<Loan> result = memberService.getActiveLoans(memberId);

        assertEquals(2, result.size());
        assertEquals(loans, result);

        verify(memberRepository).findById(memberId);
        verify(member).getLoans();
    }
}