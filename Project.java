import java.util.*;

abstract class LibraryItem {
    private String id;
    private String title;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public abstract String getType();
}

interface Borrowable {
    int getFineRate();
}

class Book extends LibraryItem implements Borrowable {
    private String author;

    public Book(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public String getType() {
        return "BOOK";
    }

    @Override
    public int getFineRate() {
        return 2;
    }
}

class Magazine extends LibraryItem implements Borrowable {
    private String issue;

    public Magazine(String id, String title, String issue) {
        super(id, title);
        this.issue = issue;
    }

    public String getIssue() {
        return issue;
    }

    @Override
    public String getType() {
        return "MAGAZINE";
    }

    @Override
    public int getFineRate() {
        return 1;
    }
}

class ReferenceBook extends LibraryItem {
    private String author;

    public ReferenceBook(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public String getType() {
        return "REFERENCE";
    }
}

abstract class Member {
    private String id;
    private String name;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract int getMaxItems();

    public abstract int getLoanPeriod();
}

class Student extends Member {
    public Student(String id, String name) {
        super(id, name);
    }

    @Override
    public int getMaxItems() {
        return 3;
    }

    @Override
    public int getLoanPeriod() {
        return 14;
    }
}

class Staff extends Member {
    public Staff(String id, String name) {
        super(id, name);
    }

    @Override
    public int getMaxItems() {
        return 4;
    }

    @Override
    public int getLoanPeriod() {
        return 21;
    }
}

class Faculty extends Member {
    public Faculty(String id, String name) {
        super(id, name);
    }

    @Override
    public int getMaxItems() {
        return 5;
    }

    @Override
    public int getLoanPeriod() {
        return 30;
    }
}

class Loan {
    private Member member;
    private LibraryItem item;
    private long dueDay;

    public Loan(Member member, LibraryItem item, long dueDay) {
        this.member = member;
        this.item = item;
        this.dueDay = dueDay;
    }

    public Member getMember() {
        return member;
    }

    public LibraryItem getItem() {
        return item;
    }

    public long getDueDay() {
        return dueDay;
    }
}

class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }
}

class ItemNotFoundException extends LibraryException {
    public ItemNotFoundException(String message) {
        super(message);
    }
}

class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String message) {
        super(message);
    }
}

class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String message) {
        super(message);
    }
}

class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String message) {
        super(message);
    }
}

class ItemNotOnLoanException extends LibraryException {
    public ItemNotOnLoanException(String message) {
        super(message);
    }
}

class Library {
    private Map<String, LibraryItem> items = new TreeMap<>();
    private Map<String, Member> members = new TreeMap<>();
    private Map<String, Loan> loans = new TreeMap<>();
    private long today = 0;

    public void addBook(String id, String title, String author) {
        items.put(id, new Book(id, title, author));
    }

    public void addMagazine(String id, String title, String issue) {
        items.put(id, new Magazine(id, title, issue));
    }

    public void addReference(String id, String title, String author) {
        items.put(id, new ReferenceBook(id, title, author));
    }

    public void addMember(String id, String name, String type) {
        Member member;

        switch (type) {
            case "STUDENT":
                member = new Student(id, name);
                break;
            case "STAFF":
                member = new Staff(id, name);
                break;
            case "FACULTY":
                member = new Faculty(id, name);
                break;
            default:
                throw new IllegalArgumentException("invalid member type");
        }

        members.put(id, member);
    }

    public void borrow(String memberId, String itemId)
            throws LibraryException {

        Member member = members.get(memberId);

        if (member == null) {
            throw new MemberNotFoundException(
                "member " + memberId + " not found"
            );
        }

        LibraryItem item = items.get(itemId);

        if (item == null) {
            throw new ItemNotFoundException(
                "item " + itemId + " not found"
            );
        }

        if (!(item instanceof Borrowable)) {
            throw new ItemNotAvailableException(
                itemId + " cannot be borrowed"
            );
        }

        if (loans.containsKey(itemId)) {
            throw new ItemNotAvailableException(
                itemId + " is on loan"
            );
        }

        int count = 0;

        for (Loan loan : loans.values()) {
            if (loan.getMember().getId().equals(memberId)) {
                count++;
            }
        }

        if (count >= member.getMaxItems()) {
            throw new BorrowLimitExceededException(
                memberId + " has reached the limit of "
                + member.getMaxItems()
            );
        }

        long dueDay = Math.addExact(today, member.getLoanPeriod());

        loans.put(itemId, new Loan(member, item, dueDay));

        System.out.println("OK due on day " + dueDay);
    }

    public void returnItem(String itemId) throws LibraryException {
        Loan loan = loans.get(itemId);

        if (loan == null) {
            if (!items.containsKey(itemId)) {
                throw new ItemNotFoundException(
                    "item " + itemId + " not found"
                );
            }

            throw new ItemNotOnLoanException(
                itemId + " is not on loan"
            );
        }

        Borrowable borrowable = (Borrowable) loan.getItem();

        long daysLate = Math.max(0L, today - loan.getDueDay());

        long fine = Math.multiplyExact(
            daysLate, borrowable.getFineRate()
        );

        loans.remove(itemId);

        System.out.println("OK fine " + fine);
    }

    public void advance(int days) {
        if (days < 0) {
            throw new IllegalArgumentException(
                "days cannot be negative"
            );
        }

        today = Math.addExact(today, days);

        System.out.println("OK today is day " + today);
    }

    public void search(String text) {
        List<LibraryItem> results = new ArrayList<>();

        for (LibraryItem item : items.values()) {
            if (item.getTitle().toLowerCase(Locale.ROOT)
                    .contains(text.toLowerCase(Locale.ROOT))) {
                results.add(item);
            }
        }

        results.sort(Comparator.comparing(
            item -> item.getTitle().toLowerCase(Locale.ROOT)
        ));

        if (results.isEmpty()) {
            System.out.println("NONE");
            return;
        }

        for (LibraryItem item : results) {
            System.out.println(
                item.getId() + "|" +
                item.getType() + "|" +
                item.getTitle()
            );
        }
    }

    public void loansByMember(String memberId) throws LibraryException {
        if (!members.containsKey(memberId)) {
            throw new MemberNotFoundException(
                "member " + memberId + " not found"
            );
        }

        List<Loan> results = new ArrayList<>();

        for (Loan loan : loans.values()) {
            if (loan.getMember().getId().equals(memberId)) {
                results.add(loan);
            }
        }

        results.sort(
            Comparator.comparingLong(Loan::getDueDay)
                .thenComparing(loan -> loan.getItem().getId())
        );

        if (results.isEmpty()) {
            System.out.println("NONE");
            return;
        }

        for (Loan loan : results) {
            System.out.println(
                loan.getItem().getId() + "|" +
                loan.getItem().getTitle() + "|" +
                loan.getDueDay()
            );
        }
    }

    public void overdue() {
        List<Loan> results = new ArrayList<>();

        for (Loan loan : loans.values()) {
            if (today > loan.getDueDay()) {
                results.add(loan);
            }
        }

        results.sort(
            Comparator.comparingLong(
                (Loan loan) -> today - loan.getDueDay()
            ).reversed()
            .thenComparing(loan -> loan.getItem().getId())
        );

        if (results.isEmpty()) {
            System.out.println("NONE");
            return;
        }

        for (Loan loan : results) {
            Borrowable borrowable = (Borrowable) loan.getItem();

            long daysLate = today - loan.getDueDay();

            long fine = Math.multiplyExact(
                daysLate, borrowable.getFineRate()
            );

            System.out.println(
                loan.getItem().getId() + "|" +
                loan.getMember().getId() + "|" +
                daysLate + "|" +
                fine
            );
        }
    }

    public void inventory() {
        if (items.isEmpty()) {
            System.out.println("NONE");
            return;
        }

        for (LibraryItem item : items.values()) {
            String status;

            if (!(item instanceof Borrowable)) {
                status = "NOT_BORROWABLE";
            } else if (loans.containsKey(item.getId())) {
                status = "ON_LOAN|" +
                    loans.get(item.getId()).getMember().getId();
            } else {
                status = "AVAILABLE";
            }

            System.out.println(
                item.getId() + "|" +
                item.getType() + "|" +
                status
            );
        }
    }

    public void processCommand(String line) throws LibraryException {
        String[] parts = line.split("\\|", -1);

        switch (parts[0]) {
            case "ADD_BOOK":
                addBook(parts[1], parts[2], parts[3]);
                System.out.println("OK");
                break;

            case "ADD_MAGAZINE":
                addMagazine(parts[1], parts[2], parts[3]);
                System.out.println("OK");
                break;

            case "ADD_REFERENCE":
                addReference(parts[1], parts[2], parts[3]);
                System.out.println("OK");
                break;

            case "ADD_MEMBER":
                addMember(parts[1], parts[2], parts[3]);
                System.out.println("OK");
                break;

            case "BORROW":
                borrow(parts[1], parts[2]);
                break;

            case "RETURN":
                returnItem(parts[1]);
                break;

            case "ADVANCE":
                advance(Integer.parseInt(parts[1]));
                break;

            case "SEARCH":
                search(parts[1]);
                break;

            case "LOANS":
                loansByMember(parts[1]);
                break;

            case "OVERDUE":
                overdue();
                break;

            case "INVENTORY":
                inventory();
                break;

            default:
                System.out.println("ERROR unknown command");
        }
    }
}

public class Project {
    public static void main(String[] args) {
        Library library = new Library();

        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();

            if (line.trim().isEmpty()) {
                continue;
            }

            try {
                library.processCommand(line);
            } catch (LibraryException e) {
                System.out.println("ERROR " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("ERROR " + e.getMessage());
            } catch (ArithmeticException e) {
                System.out.println("ERROR numeric value out of range");
            } catch (Exception e) {
                System.out.println("ERROR invalid command");
            }
        }

        scanner.close();
    }
}