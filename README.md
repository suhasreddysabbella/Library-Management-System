# Library Management System

## 1. Project Description

This project is a console-based Library Management System developed using Java.

It manages library items, members, borrowing and returning operations, due dates, overdue fines, and inventory.

The system accepts commands through standard input and displays the corresponding results in the terminal.

## 2. Features

- Add books, magazines, and reference books.
- Register students, staff, and faculty members.
- Borrow and return library items.
- Calculate due dates based on member type.
- Calculate fines for overdue items.
- Search items by title.
- Display loans belonging to a member.
- Display overdue items.
- View the complete library inventory.
- Handle errors using custom exceptions.

## 3. Technologies Used

- Java
- Java Collections Framework
- Object-Oriented Programming
- VS Code

## 4. Project Structure

The project is implemented in a single Java source file:

- `Project.java` – Contains all classes, interfaces, library operations, and the main method.

## 5. Member Borrowing Rules

| Member Type | Maximum Items | Loan Period |
|---|---:|---:|
| Student | 3 | 14 days |
| Staff | 4 | 21 days |
| Faculty | 5 | 30 days |

## 6. Fine Calculation

| Item Type | Fine Per Day |
|---|---:|
| Book | ₹2 |
| Magazine | ₹1 |
| Reference Book | Cannot be borrowed |

Fine is calculated only when an item is returned after its due date.

**Fine = Days Late × Fine Per Day**

## 7. Available Commands

| Command | Description |
|---|---|
| `ADD_BOOK|id|title|author` | Add a book |
| `ADD_MAGAZINE|id|title|issue` | Add a magazine |
| `ADD_REFERENCE|id|title|author` | Add a reference book |
| `ADD_MEMBER|id|name|type` | Register a member |
| `BORROW|memberId|itemId` | Borrow an item |
| `RETURN|itemId` | Return an item |
| `ADVANCE|days` | Advance the simulated day |
| `SEARCH|text` | Search items by title |
| `LOANS|memberId` | Display a member's active loans |
| `OVERDUE` | Display overdue items |
| `INVENTORY` | Display all library items |

Member types: `STUDENT`, `STAFF`, `FACULTY`.

## 8. How to Compile and Run

Make sure Java is installed.

Open the project folder in the terminal and execute:

```bash
javac Project.java
java Project
```

The program reads commands until the end of input (EOF).

On Windows Terminal, press `Ctrl + Z` followed by `Enter` to signal EOF.

## 9. Object-Oriented Programming Concepts

The project demonstrates:

- **Inheritance:** Book, Magazine, and ReferenceBook extend LibraryItem.
- **Abstraction:** LibraryItem and Member are abstract classes.
- **Interfaces:** Borrowable defines borrowing-related behaviour.
- **Polymorphism:** Different item and member types provide their own implementations.
- **Encapsulation:** Fields are private and accessed through methods.
- **Exception Handling:** Custom exceptions handle library-related errors.

## 10. Time Management

The library uses a simulated day counter starting at day 0. Time advances only through the `ADVANCE` command. The system does not depend on the computer's actual date or time.