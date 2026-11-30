
package pd14.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd14.dto.CreateLoanCommand;
import pd14.dto.ReturnBookCommand;
import pd14.exception.BookNotAvailableException;
import pd14.mapper.LoanMapper;
import pd14.model.Book;
import pd14.model.Loan;
import pd14.repository.BookRepository;
import pd14.repository.LoanRepository;
import pd14.repository.MemberRepository;
import pd14.service.BookService;
import pd14.service.LoanService;
import pd14.service.MemberService;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanIntegrationTest {

    private BookRepository bookRepository;
    private MemberRepository memberRepository;
    private LoanRepository loanRepository;

    private BookService bookService;
    private MemberService memberService;
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        bookRepository = new BookRepository();
        memberRepository = new MemberRepository();
        loanRepository = new LoanRepository();

        bookService = new BookService(bookRepository);
        memberService = new MemberService(memberRepository);

        LoanMapper loanMapper = new LoanMapper();

        loanService = new LoanService(
            memberService,
            bookService,
            loanRepository,
            loanMapper
        );
    }

    @Test
    void shouldBorrowBookAndSaveLoan() {
        memberService.register("Paweł", "pawel@gmail.com");

        Book book = bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            5
        );

        CreateLoanCommand command =
            new CreateLoanCommand(1L, book.getId());

        var result = loanService.borrow(command);

        assertThat(result).isNotNull();

        assertThat(book.getAvailableCopies()).isEqualTo(4);

        assertThat(loanRepository.findAll()).hasSize(1);

        Loan savedLoan = loanRepository.findAll().get(0);

        assertThat(savedLoan.getBook()).isSameAs(book);
        assertThat(savedLoan.getMember().getId()).isEqualTo(1L);
        assertThat(savedLoan.isActive()).isTrue();
        assertThat(savedLoan.getReturnedAt()).isNull();
        assertThat(savedLoan.getDueDate())
            .isEqualTo(savedLoan.getBorrowedAt()
                .toLocalDate().plusDays(7));
    }

    @Test
    void shouldReturnBookAndIncreaseAvailableCopies() {
        memberService.register("Paweł", "pawel@gmail.com");

        Book book = bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            5
        );

        CreateLoanCommand createCommand =
            new CreateLoanCommand(1L, book.getId());

        loanService.borrow(createCommand);

        Loan savedLoan = loanRepository.findAll().get(0);

        ReturnBookCommand returnCommand =
            new ReturnBookCommand(savedLoan.getId());

        loanService.returnBook(returnCommand);

        assertThat(savedLoan.isActive()).isFalse();
        assertThat(savedLoan.getReturnedAt()).isNotNull();

        assertThat(book.getAvailableCopies()).isEqualTo(5);
    }

    @Test
    void shouldThrowExceptionWhenBookIsNotAvailable() {
        memberService.register("Paweł", "pawel@gmail.com");

        Book book = bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            0
        );

        CreateLoanCommand command =
            new CreateLoanCommand(1L, book.getId());

        assertThatThrownBy(() -> loanService.borrow(command))
            .isInstanceOf(BookNotAvailableException.class);

        assertThat(loanRepository.findAll()).isEmpty();
        assertThat(book.getAvailableCopies()).isZero();
    }

    @Test
    void shouldFindOverdueLoans() {
        memberService.register("Paweł", "pawel@gmail.com");

        Book book = bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            5
        );

        var member = memberService.findById(1L);

        Loan overdueLoan = new Loan(
            loanRepository.generateId(),
            book,
            member,
            LocalDateTime.now().minusDays(10),
            LocalDate.now().minusDays(3),
            null,
            true
        );

        loanRepository.save(overdueLoan);

        var overdueLoans = loanService.findOverdue();

        assertThat(overdueLoans).hasSize(1);
    }
}
