package library;

import java.time.LocalDate;

public class Loan {

    public static final int LOAN_DAYS = 14;

    private final Member member;
    private final Copy copy;
    private final LocalDate startDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Member member, Copy copy, LocalDate startDate) {
        this.member = member;
        this.copy = copy;
        this.startDate = startDate;
        this.dueDate = startDate.plusDays(LOAN_DAYS);
    }

    public Member getMember() { return member; }
    public Copy getCopy() { return copy; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public boolean isOpen() {
        return returnDate == null;
    }

    // a loan is late when the reference day (return day, or today if still open) is after the due date
    public boolean isLate(LocalDate today) {
        LocalDate reference = isOpen() ? today : returnDate;
        return reference.isAfter(dueDate);
    }

    // package-private: called by Library.returnCopy
    void close(LocalDate date) {
        if (date.isBefore(startDate)) {
            throw new IllegalArgumentException("Return date is before the start date");
        }
        this.returnDate = date;
    }
}
