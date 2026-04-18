package com.labtrack.model;

import java.sql.Date;

public class Loan {

    private int    loanId;
    private int    equipmentId;
    private int    userId;
    private Date   borrowDate;
    private Date   returnDate;      // null = still on loan
    // denormalized display fields
    private String equipmentName;
    private String userName;

    public Loan() {}

    public Loan(int loanId, int equipmentId, int userId,
                Date borrowDate, Date returnDate) {
        this.loanId      = loanId;
        this.equipmentId = equipmentId;
        this.userId      = userId;
        this.borrowDate  = borrowDate;
        this.returnDate  = returnDate;
    }

    // Constructor without ID (for INSERT)
    public Loan(int equipmentId, int userId, Date borrowDate) {
        this.equipmentId = equipmentId;
        this.userId      = userId;
        this.borrowDate  = borrowDate;
    }

    public int    getLoanId()       { return loanId; }
    public int    getEquipmentId()  { return equipmentId; }
    public int    getUserId()       { return userId; }
    public Date   getBorrowDate()   { return borrowDate; }
    public Date   getReturnDate()   { return returnDate; }
    public String getEquipmentName(){ return equipmentName; }
    public String getUserName()     { return userName; }

    public void setLoanId(int loanId)              { this.loanId       = loanId; }
    public void setEquipmentId(int equipmentId)    { this.equipmentId  = equipmentId; }
    public void setUserId(int userId)              { this.userId       = userId; }
    public void setBorrowDate(Date borrowDate)     { this.borrowDate   = borrowDate; }
    public void setReturnDate(Date returnDate)     { this.returnDate   = returnDate; }
    public void setEquipmentName(String n)         { this.equipmentName = n; }
    public void setUserName(String n)              { this.userName      = n; }

    public boolean isActive() { return returnDate == null; }

    @Override
    public String toString() {
        String eq   = (equipmentName != null) ? equipmentName : "EQ#" + equipmentId;
        String usr  = (userName      != null) ? userName      : "User#" + userId;
        String ret  = (returnDate    != null) ? returnDate.toString() : "Not returned";
        return String.format("[%d] %-28s -> %-22s | Borrowed: %s | Returned: %s",
                loanId, eq, usr, borrowDate, ret);
    }
}
