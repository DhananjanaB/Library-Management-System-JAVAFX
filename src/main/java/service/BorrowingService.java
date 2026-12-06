package service;

import dto.BookDTO;
import dto.BorrowingDTO;
import dto.MemberDTO;
import entity.Borrowing;
import repository.BorrowingRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BorrowingService {

    private final BorrowingRepository borrowingRepository = new BorrowingRepository();

    public void issueBook(MemberDTO member, BookDTO book, LocalDate issueDate, LocalDate dueDate)
            throws SQLException {
        if (member == null) {
            throw new IllegalArgumentException("Select a member");
        }
        if (book == null) {
            throw new IllegalArgumentException("Select a book");
        }
        if (issueDate == null || dueDate == null) {
            throw new IllegalArgumentException("Pick the issue date and the due date");
        }
        if (dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("The due date can't be before the issue date");
        }
        if (borrowingRepository.hasActiveBorrowing(member.getId(), book.getId())) {
            throw new IllegalArgumentException(member.getFullName() + " already has this book");
        }
        if (!borrowingRepository.issue(member.getId(), book.getId(), issueDate, dueDate)) {
            throw new IllegalArgumentException("No copies of this book are left");
        }
    }

    public void returnBook(BorrowingDTO borrowing, LocalDate returnDate) throws SQLException {
        if (borrowing == null) {
            throw new IllegalArgumentException("Select a borrowed book");
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Pick the return date");
        }
        if (returnDate.isBefore(borrowing.getIssueDate())) {
            throw new IllegalArgumentException("The return date can't be before the issue date");
        }
        if (!borrowingRepository.returnBook(borrowing.getBorrowId(), returnDate)) {
            throw new IllegalArgumentException("This book was already returned");
        }
    }

    public List<BorrowingDTO> getActiveBorrowings() throws SQLException {
        return borrowingRepository.findActive().stream().map(this::toDto).toList();
    }

    public List<BorrowingDTO> getHistory() throws SQLException {
        return borrowingRepository.findAll().stream().map(this::toDto).toList();
    }

    /** Entity -> DTO (coming from the database). The status is calculated here. */
    private BorrowingDTO toDto(Borrowing b) {
        return new BorrowingDTO(b.getBorrowId(), b.getMemberId(), b.getMemberName(),
                b.getBookId(), b.getBookTitle(), b.getIssueDate(), b.getDueDate(),
                b.getReturnDate(), b.getStatus());
    }
}