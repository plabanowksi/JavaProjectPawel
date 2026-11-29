
package pd14.service;

import lombok.RequiredArgsConstructor;
import pd14.dto.BookDto;
import pd14.exception.BookNotFoundException;
import pd14.exception.IsbnCantBeNullException;
import pd14.mapper.BookMapper;
import pd14.model.Book;
import pd14.repository.BookRepository;

import java.util.List;

@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public Book addBook(String isbn, String title, String author,
                        int year, int availableCopies) {

        Long bookId = bookRepository.generateId();

        Book book = new Book(
            bookId,
            isbn,
            title,
            author,
            year,
            availableCopies
        );

        bookRepository.save(book);

        return book;
    }

    public Book findByIsbn(String isbn) {

        if (isbn == null || isbn.isBlank()) {
            throw new IsbnCantBeNullException();
        }

        return bookRepository.findAll().stream()
            .filter(book -> isbn.equals(book.getIsbn()))
            .findFirst()
            .orElseThrow(() -> new BookNotFoundException(isbn));
    }

    public Book findById(Long bookId) {

        Book book = bookRepository.findById(bookId);

        if (book == null) {
            throw new BookNotFoundException(bookId);
        }

        return book;
    }

    public List<Book> findAvailable() {

        return bookRepository.findAll().stream()
            .filter(book -> book.getAvailableCopies() > 0)
            .toList();
    }

    public List<BookDto> search(String query) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        String normalizedQuery = query.trim().toLowerCase();

        return bookRepository.findAll().stream()
            .filter(book -> matches(book, normalizedQuery))
            .map(BookMapper::toDto)
            .toList();
    }

    private boolean matches(Book book, String query) {

        return containsIgnoreCase(book.getTitle(), query)
            || containsIgnoreCase(book.getAuthor(), query)
            || containsIgnoreCase(book.getIsbn(), query);
    }

    private boolean containsIgnoreCase(String field, String query) {

        return field != null
            && field.toLowerCase().contains(query);
    }
}
