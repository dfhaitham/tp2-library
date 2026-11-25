package library;

import java.util.Locale;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {

    public static final int MAX_LOANS = 5;

    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Copy> copies = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        if (books.containsKey(book.getIsbn())) {
            throw new IllegalArgumentException("Book already registered: " + book.getIsbn());
        }
        books.put(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        }
        if (copies.containsKey(inventoryNumber)) {
            throw new IllegalArgumentException("Copy already registered: " + inventoryNumber);
        }
        copies.put(inventoryNumber, new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        if (members.containsKey(member.getNumber())) {
            throw new IllegalArgumentException("Member already registered: " + member.getNumber());
        }
        members.put(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        }
        return copy;
    }

    public Member findMember(String memberNumber) {
        Member member = members.get(memberNumber);
        if (member == null) {
            throw new IllegalArgumentException("Unknown member: " + memberNumber);
        }
        return member;
    }

    public int openLoansOf(String memberNumber) {
        int count = 0;
        for (Loan loan : loans) {
            if (loan.isOpen() && loan.getMember().getNumber().equals(memberNumber)) {
                count++;
            }
        }
        return count;
    }

    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Member member = findMember(memberNumber);      // IllegalArgumentException if unknown
        Copy copy = findCopy(inventoryNumber);         // IllegalArgumentException if unknown

        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy not available: " + inventoryNumber);
        }
        if (openLoansOf(memberNumber) >= MAX_LOANS) {
            throw new IllegalStateException("Member has already " + MAX_LOANS + " loans in progress");
        }

        Loan loan = new Loan(member, copy, today);
        loans.add(loan);
        copy.setAvailable(false);
        return loan;
    }

    public Loan returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = findCopy(inventoryNumber);
        for (Loan loan : loans) {
            if (loan.isOpen() && loan.getCopy().equals(copy)) {
                loan.close(today);
                copy.setAvailable(true);
                return loan;
            }
        }
        throw new IllegalStateException("Copy is not lent: " + inventoryNumber);
    }
    public List<Book> searchByTitle(String keyword) {
        if (keyword == null) {
            throw new IllegalArgumentException("Keyword cannot be null");
        }
        String k = keyword.toLowerCase(Locale.ROOT);
        List<Book> result = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(k)) {
                result.add(book);
            }
        }
        return result;
    }
}
