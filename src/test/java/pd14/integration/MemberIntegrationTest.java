
package pd14.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd14.model.Member;
import pd14.repository.MemberRepository;
import pd14.service.MemberService;

import static org.assertj.core.api.Assertions.assertThat;

class MemberIntegrationTest {

    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberRepository = new MemberRepository();
        memberService = new MemberService(memberRepository);
    }

    @Test
    void shouldRegisterMemberAndSaveItInRepository() {
        var result = memberService.register(
            "Paweł",
            "pawel@gmail.com"
        );

        assertThat(result).isNotNull();

        Member savedMember = memberRepository.findById(1L);

        assertThat(savedMember).isNotNull();
        assertThat(savedMember.getName()).isEqualTo("Paweł");
        assertThat(savedMember.getEmail()).isEqualTo("pawel@gmail.com");
    }

    @Test
    void shouldFindRegisteredMemberById() {
        memberService.register("Paweł", "pawel@gmail.com");

        Member member = memberService.findById(1L);

        assertThat(member).isNotNull();
        assertThat(member.getId()).isEqualTo(1L);
        assertThat(member.getName()).isEqualTo("Paweł");
    }

    @Test
    void shouldReturnEmptyActiveLoansForNewMember() {
        memberService.register("Paweł", "pawel@gmail.com");

        var activeLoans = memberService.getActiveLoans(1L);

        assertThat(activeLoans).isEmpty();
    }
}
