package pd14.mapper;

import pd14.dto.BookDto;
import pd14.model.Book;

public class BookMapper {

    public static BookDto toDto(Book book) {
        return new BookDto(
            book.getId(),
            book.getIsbn(),
            book.getTitle(),
            book.getAuthor(),
            book.getYear(),
            book.getAvailableCopies()
        );
    }

    public static Book toEntity(BookDto dto) {
        return new Book(
            dto.id(),
            dto.isbn(),
            dto.title(),
            dto.author(),
            dto.year(),
            dto.availableCopies()
        );
    }
}