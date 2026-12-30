package com.smartlibrary.models;

public class IssuedBook {
    private int issueId;
    private String bookTitle;
    private String bookAuthor;
    private String studentName;
    private String issueDate;
    private String returnDate;
    private int isReturned;
    private int bookId;

    public IssuedBook(int issueId, String bookTitle, String bookAuthor, String studentName,
                      String issueDate, String returnDate, int isReturned, int bookId) {
        this.issueId = issueId;
        this.bookTitle = bookTitle;
        this.bookAuthor = bookAuthor;
        this.studentName = studentName;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
        this.isReturned = isReturned;
        this.bookId = bookId;
    }

    public int getIssueId() { return issueId; }
    public String getBookTitle() { return bookTitle; }
    public String getBookAuthor() { return bookAuthor; }
    public String getStudentName() { return studentName; }
    public String getIssueDate() { return issueDate; }
    public String getReturnDate() { return returnDate; }
    public boolean isReturned() { return isReturned == 1; }
    public int getBookId() { return bookId; }
}
