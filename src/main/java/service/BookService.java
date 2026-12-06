package service;

import dto.BookDTO;
import entity.Book;
import repository.BookRepository;

import java.sql.SQLException;
import java.util.List;

public class BookService {

    private final BookRepository bookRepository = new BookRepository();

    public void addBook(BookDTO dto) throws SQLException {
        validate(dto);
        if (bookRepository.exists(dto.getId().trim())) {
            throw new IllegalArgumentException("Book ID " + dto.getId().trim() + " already exists");
        }
        bookRepository.save(toEntity(dto));
    }

    public void updateBook(BookDTO dto) throws SQLException {
        validate(dto);
        bookRepository.update(toEntity(dto));
    }

    public void deleteBook(String id) throws SQLException {
        bookRepository.delete(id);
    }

    public List<BookDTO> getAllBooks() throws SQLException {
        return bookRepository.findAll().stream().map(this::toDto).toList();
    }

    private void validate(BookDTO dto) {
        if (dto.getId().trim().isEmpty() || dto.getTitle().trim().isEmpty()
                || dto.getAuthor().trim().isEmpty() || dto.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Fill in all the fields");
        }
        if (dto.getYear() < 1000 || dto.getYear() > java.time.Year.now().getValue()) {
            throw new IllegalArgumentException("Enter a valid published year");
        }
        if (dto.getQty() < 1) {
            throw new IllegalArgumentException("Quantity must be 1 or more");
        }
    }

    /** DTO -> Entity (going to the database). */
    private Book toEntity(BookDTO dto) {
        return new Book(dto.getId().trim(), dto.getTitle().trim(), dto.getAuthor().trim(),
                dto.getCategory().trim(), dto.getYear(), dto.getQty());
    }

    /** Entity -> DTO (coming from the database). */
    private BookDTO toDto(Book book) {
        return new BookDTO(book.getId(), book.getTitle(), book.getAuthor(),
                book.getCategory(), book.getYear(), book.getQty());
    }
}