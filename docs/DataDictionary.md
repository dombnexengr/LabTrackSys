# Data Dictionary — Laboratory Equipment Tracking System

---

## Table: Locations

| Column      | Data Type    | Constraints         | Description                        |
|-------------|--------------|---------------------|------------------------------------|
| location_id | INT          | PK, IDENTITY(1,1)   | Unique identifier for the lab      |
| lab_name    | VARCHAR(100) | NOT NULL            | Descriptive name of the laboratory |

---

## Table: Equipment

| Column       | Data Type    | Constraints                                          | Description                                 |
|--------------|--------------|------------------------------------------------------|---------------------------------------------|
| equipment_id | INT          | PK, IDENTITY(1,1)                                    | Unique identifier for the equipment item    |
| name         | VARCHAR(100) | NOT NULL                                             | Common name of the equipment                |
| category     | VARCHAR(50)  | NOT NULL                                             | Equipment type (Microscopy, Electronics…)   |
| status       | VARCHAR(20)  | NOT NULL, DEFAULT 'Available', CHECK (see below)     | Current availability status                 |
| location_id  | INT          | NOT NULL, FK → Locations(location_id)                | Lab where the item is stored                |

**Status allowed values:** `Available` | `On Loan` | `Under Maintenance`

---

## Table: Users

| Column  | Data Type    | Constraints                            | Description                         |
|---------|--------------|----------------------------------------|-------------------------------------|
| user_id | INT          | PK, IDENTITY(1,1)                      | Unique identifier for the user      |
| name    | VARCHAR(100) | NOT NULL                               | Full name of the user               |
| role    | VARCHAR(50)  | NOT NULL, CHECK (see below)            | User's role in the institution      |

**Role allowed values:** `Student` | `Researcher` | `Faculty` | `Staff`

---

## Table: Loans

| Column       | Data Type | Constraints                              | Description                                           |
|--------------|-----------|------------------------------------------|-------------------------------------------------------|
| loan_id      | INT       | PK, IDENTITY(1,1)                        | Unique identifier for the loan record                 |
| equipment_id | INT       | NOT NULL, FK → Equipment(equipment_id)   | Equipment being borrowed                              |
| user_id      | INT       | NOT NULL, FK → Users(user_id)            | User who borrowed the equipment                       |
| borrow_date  | DATE      | NOT NULL, DEFAULT GETDATE()              | Date the equipment was taken out                      |
| return_date  | DATE      | NULL                                     | Date returned; NULL = item still on loan              |

**Business rule:** `return_date >= borrow_date` (enforced by CHECK constraint)

---

## Indexes and Keys Summary

| Table     | Key Type | Column(s)            |
|-----------|----------|----------------------|
| Locations | PK       | location_id          |
| Equipment | PK       | equipment_id         |
| Equipment | FK       | location_id          |
| Users     | PK       | user_id              |
| Loans     | PK       | loan_id              |
| Loans     | FK       | equipment_id         |
| Loans     | FK       | user_id              |
