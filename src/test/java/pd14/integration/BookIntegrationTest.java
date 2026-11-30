
package pd14.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd14.model.Book;
import pd14.repository.BookRepository;
import pd14.service.BookService;

import static org.assertj.core.api.Assertions.assertThat;

class BookIntegrationTest {

    private BookRepository bookRepository;
    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookRepository = new BookRepository();
        bookService = new BookService(bookRepository);
    }

    @Test
    void shouldAddBookAndSaveItInRepository() {
        Book book = bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            5
        );

        assertThat(book).isNotNull();

        Book savedBook = bookRepository.findById(book.getId());

        assertThat(savedBook).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo("Effective Java");
        assertThat(savedBook.getAuthor()).isEqualTo("Joshua Bloch");
        assertThat(savedBook.getAvailableCopies()).isEqualTo(5);
    }

    @Test
    void shouldFindBookByIsbn() {
        bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            5
        );

        Book book = bookService.findByIsbn("9780134685991");

        assertThat(book.getTitle()).isEqualTo("Effective Java");
    }

    @Test
    void shouldReturnOnlyAvailableBooks() {
        bookService.addBook(
            "111",
            "Available Book",
            "Author One",
            2020,
            3
        );

        bookService.addBook(
            "222",
            "Unavailable Book",
            "Author Two",
            2021,
            0
        );

        // when
        var availableBooks = bookService.findAvailable();

        // then
        assertThat(availableBooks)
            .hasSize(1)
            .extracting(Book::getTitle)
            .containsExactly("Available Book");
    }

    @Test
    void shouldSearchBooksByTitle() {
        // given
        bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            5
        );

        var results = bookService.search("effective");

        assertThat(results).hasSize(1);
    }

    @Test
    void shouldReturnEmptyListWhenSearchQueryIsBlank() {
        bookService.addBook(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018,
            5
        );

        var results = bookService.search(" ");

        assertThat(results).isEmpty();
    }
}
