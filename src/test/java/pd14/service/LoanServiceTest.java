
package pd14.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pd14.dto.CreateLoanCommand;
import pd14.dto.LoanDto;
import pd14.dto.ReturnBookCommand;
import pd14.exception.BookNotAvailableException;
import pd14.exception.LoanLimitExceededException;
import pd14.exception.LoanNotFoundException;
import pd14.mapper.LoanMapper;
import pd14.model.Book;
import pd14.model.Loan;
import pd14.model.Member;
import pd14.repository.LoanRepository;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private MemberService memberService;

    @Mock
    private BookService bookService;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private LoanMapper loanMapper;

    @InjectMocks
    private LoanService loanService;

    @Test
    void shouldBorrowBookSuccessfully() {
        // given
        CreateLoanCommand command = new CreateLoanCommand(1L, 2L);

        Member member = mock(Member.class);
        Book book = mock(Book.class);
        LoanDto expectedDto = mock(LoanDto.class);

        when(memberService.findById(command.memberId()))
            .thenReturn(member);

        when(bookService.findById(command.bookId()))
            .thenReturn(book);

        when(book.getAvailableCopies()).thenReturn(1);
        when(member.canBorrow()).thenReturn(true);

        when(loanRepository.generateId()).thenReturn(100L);

        when(loanMapper.toDto(any(Loan.class)))
            .thenReturn(expectedDto);

        // when
        LoanDto result = loanService.borrow(command);

        // then
        assertThat(result).isSameAs(expectedDto);

        verify(book).borrow();
        verify(loanRepository).save(any(Loan.class));
        verify(loanMapper).toDto(any(Loan.class));
    }

    @Test
    void shouldThrowExceptionWhenBookIsNotAvailable() {

        CreateLoanCommand command = new CreateLoanCommand(1L, 2L);
        Member member = mock(Member.class);
        Book book = mock(Book.class);

        when(memberService.findById(command.memberId()))
            .thenReturn(member);

        when(bookService.findById(command.bookId()))
            .thenReturn(book);

        when(book.getAvailableCopies()).thenReturn(0);

        assertThrows(
            BookNotAvailableException.class,
            () -> loanService.borrow(command)
        );

        verify(book, never()).borrow();
        verifyNoInteractions(loanRepository);
        verifyNoInteractions(loanMapper);
    }

    @Test
    void shouldThrowExceptionWhenMemberExceededLoanLimit() {
        CreateLoanCommand command = new CreateLoanCommand(1L, 2L);

        Member member = mock(Member.class);
        Book book = mock(Book.class);

        when(memberService.findById(command.memberId()))
            .thenReturn(member);

        when(bookService.findById(command.bookId()))
            .thenReturn(book);

        when(book.getAvailableCopies()).thenReturn(1);
        when(member.canBorrow()).thenReturn(false);

        assertThrows(
            LoanLimitExceededException.class,
            () -> loanService.borrow(command)
        );

        verify(book, never()).borrow();
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void shouldSaveLoanWithCorrectData() {
        Member member = mock(Member.class);
        Book book = mock(Book.class);
        LoanDto expectedDto = mock(LoanDto.class);

        CreateLoanCommand command =
            new CreateLoanCommand(1L, 2L);

        when(memberService.findById(command.memberId()))
            .thenReturn(member);

        when(bookService.findById(command.bookId()))
            .thenReturn(book);
        when(book.getAvailableCopies()).thenReturn(5);
        when(member.canBorrow()).thenReturn(true);
        when(loanRepository.generateId()).thenReturn(15L);
        when(loanMapper.toDto(any(Loan.class)))
            .thenReturn(expectedDto);

        loanService.borrow(command);

        ArgumentCaptor<Loan> captor =
            ArgumentCaptor.forClass(Loan.class);

        verify(loanRepository).save(captor.capture());

        Loan savedLoan = captor.getValue();

        assertNotNull(savedLoan);
        assertEquals(15L, savedLoan.getId());
        assertEquals(book, savedLoan.getBook());
        assertEquals(member, savedLoan.getMember());
        assertNotNull(savedLoan.getBorrowedAt());
        assertEquals(
            savedLoan.getBorrowedAt().toLocalDate().plusDays(7),
            savedLoan.getDueDate()
        );
        assertNull(savedLoan.getReturnedAt());
        assertTrue(savedLoan.isActive());
    }

    @Test
    void shouldReturnBookSuccessfully() {
        Loan loan = mock(Loan.class);

        ReturnBookCommand command =
            new ReturnBookCommand(10L);

        when(loanRepository.findById(10L)).thenReturn(loan);
        when(loan.isActive()).thenReturn(true);

        loanService.returnBook(command);

        verify(loanRepository).findById(10L);
        verify(loan).returnBook(loan);
    }

    @Test
    void shouldThrowExceptionWhenLoanDoesNotExist() {
        ReturnBookCommand command =
            new ReturnBookCommand(10L);

        when(loanRepository.findById(10L)).thenReturn(null);

        assertThrows(
            LoanNotFoundException.class,
            () -> loanService.returnBook(command)
        );

        verify(loanRepository).findById(10L);
    }

    @Test
    void shouldThrowExceptionWhenBookWasAlreadyReturned() {
        Loan loan = mock(Loan.class);

        ReturnBookCommand command =
            new ReturnBookCommand(10L);

        when(loanRepository.findById(10L)).thenReturn(loan);
        when(loan.isActive()).thenReturn(false);

        assertThrows(
            IllegalStateException.class,
            () -> loanService.returnBook(command)
        );

        verify(loan, never()).returnBook(any());
    }

    @Test
    void shouldReturnOnlyOverdueLoans() {
        Loan overdueLoan = mock(Loan.class);
        Loan activeLoan = mock(Loan.class);

        LoanDto overdueDto = mock(LoanDto.class);

        when(loanRepository.findAll())
            .thenReturn(List.of(overdueLoan, activeLoan));

        when(overdueLoan.isOverdue()).thenReturn(true);
        when(activeLoan.isOverdue()).thenReturn(false);

        when(loanMapper.toDto(overdueLoan))
            .thenReturn(overdueDto);

        List<LoanDto> result = loanService.findOverdue();

        assertEquals(1, result.size());
        assertEquals(overdueDto, result.get(0));

        verify(loanRepository).findAll();
        verify(loanMapper).toDto(overdueLoan);
        verify(loanMapper, never()).toDto(activeLoan);
    }


    @Test
    void shouldReturnEmptyListWhenNoOverdueLoansExist() {
        Loan loan = mock(Loan.class);

        when(loanRepository.findAll())
            .thenReturn(List.of(loan));

        when(loan.isOverdue()).thenReturn(false);

        List<LoanDto> result = loanService.findOverdue();

        assertTrue(result.isEmpty());

        verify(loanRepository).findAll();
        verifyNoInteractions(loanMapper);
    }


    @Test
    void shouldReturnEmptyListWhenNoLoansExist() {
        when(loanRepository.findAll()).thenReturn(List.of());

        List<LoanDto> result = loanService.findOverdue();

        assertTrue(result.isEmpty());

        verify(loanRepository).findAll();
        verifyNoInteractions(loanMapper);
    }
}
