package pd14.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pd14.exception.BookNotFoundException;
import pd14.exception.IsbnCantBeNullException;
import pd14.model.Book;
import pd14.repository.BookRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.LIST;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private static Book createBook(Long id, String isbn, String title, String author, int year, int copies) {
        return new Book(id, isbn, title, author, year, copies);
    }

    @Test
    void shouldSaveBook() {
        when(bookRepository.generateId()).thenReturn(11L);

        var result = bookService.addBook(
            "21-232-2323-44",
            "Wiedzmin",
            "author",
            2005,
            6
        );

        assertNotNull(result);
        assertThat(result).usingRecursiveComparison().isEqualTo(
            new Book(
                11L,
                "21-232-2323-44",
                "Wiedzmin",
                "author",
                2005,
                6
            )
        );
        verify(bookRepository).generateId();
        verify(bookRepository).save(result);
    }

    @Test
    void shouldThrowIsbnCantBeNullExceptionWhenIsbnIsNull() {
        assertThrows(IsbnCantBeNullException.class, () -> bookService.findByIsbn(null));
        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldReturnBookWhenFoundByIsbn() {
        Book book = createBook(4L, "2323-2323", "sdasd", "dasda", 2005, 5);
        when(bookRepository.findAll()).thenReturn(List.of(book));
        Book found = bookService.findByIsbn("2323-2323");

        assertEquals(book, found);
    }

    @Test
    void shouldThrowIBookNotFoundExceptionWhenBookIdIsNull() {
        assertThrows(BookNotFoundException.class, () -> bookService.findById(null));
    }

    @Test
    void shouldReturnBookWhenFoundById() {
        Book book = createBook(4L, "2323-2323", "sdasd", "dasda", 2005, 5);
        when(bookRepository.findById(4L)).thenReturn(book);
        Book found = bookService.findById(4L);

        assertEquals(book, found);
    }

    @Test
    void shouldReturnOnlyBooksWithAvailableCopiesGreaterThanZero() {
        Book available = createBook(1L, "111", "Book A", "Author A", 2020, 2);
        Book unavailable = createBook(2L, "222", "Book B", "Author B", 2021, 0);
        when(bookRepository.findAll()).thenReturn(List.of(available, unavailable));

        List<Book> result = bookService.findAvailable();

        assertThat(result).asInstanceOf(LIST).containsExactlyInAnyOrder(available);
    }

    @Test
    void shouldFindBooksByTitle() {
        Book book = createBook(
            1L, "111", "Wiedzmin", "Andrzej Sapkowski", 1990, 3
        );

        when(bookRepository.findAll())
            .thenReturn(List.of(book));

        var result = bookService.search("wiedzmin");

        assertEquals(1, result.size());
        assertEquals("Wiedzmin", result.get(0).title());
    }

    @Test
    void shouldSearchBooksIgnoringCase() {
        Book book = createBook(
            1L, "111", "Wiedzmin", "Andrzej Sapkowski", 1990, 3
        );

        when(bookRepository.findAll())
            .thenReturn(List.of(book));

        var result = bookService.search("WIEDZMIN");

        assertEquals(1, result.size());
    }

    @Test
    void shouldFindBooksByAuthor() {
        Book book = createBook(
            1L, "111", "Wiedzmin", "Andrzej Sapkowski", 1990, 3
        );

        when(bookRepository.findAll())
            .thenReturn(List.of(book));

        var result = bookService.search("sapkowski");

        assertEquals(1, result.size());
    }

    @Test
    void shouldReturnEmptyListWhenSearchQueryIsBlank() {
        var result = bookService.search("   ");

        assertThat(result).isEmpty();

        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldReturnEmptyListWhenBookDoesNotMatchSearch() {
        Book book = createBook(
            1L, "111", "Wiedzmin", "Andrzej Sapkowski", 1990, 3
        );

        when(bookRepository.findAll())
            .thenReturn(List.of(book));

        var result = bookService.search("Harry Potter");

        assertThat(result).isEmpty();
    }
}