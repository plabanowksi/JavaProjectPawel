package pd14.mapper;

import pd14.dto.LoanDto;
import pd14.model.Loan;

public class LoanMapper {
    public LoanDto toDto(Loan loan) {
        return new LoanDto(
            loan.getId(),
            loan.getBook(),
            loan.getMember(),
            loan.getBorrowedAt(),
            loan.getDueDate(),
            loan.getReturnedAt()
        );
    }
}
