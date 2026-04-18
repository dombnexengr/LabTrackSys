# Entity-Relationship Diagram — Laboratory Equipment Tracking System
## Crow's Foot Notation

```
LOCATIONS                    EQUIPMENT
+------------------+         +---------------------+
| PK location_id   |1      ∞ | PK equipment_id     |
|    lab_name      |-------- |    name             |
+------------------+         |    category         |
                              |    status           |
                              | FK location_id      |
                              +---------------------+
                                       |
                                       | 1
                                       |
                                       | ∞
                              +---------------------+
                              |  LOANS              |
USERS                         | PK loan_id          |
+------------------+    ∞     | FK equipment_id     |
| PK user_id       |--------- | FK user_id          |
|    name          | 1        |    borrow_date      |
|    role          |          |    return_date      |
+------------------+          +---------------------+
```

## Relationships

| Relationship               | Type       | Description                                       |
|----------------------------|------------|---------------------------------------------------|
| Locations → Equipment      | One-to-Many| One lab contains zero or more equipment items     |
| Equipment → Loans          | One-to-Many| One piece of equipment appears in many loan records|
| Users → Loans              | One-to-Many| One user can create many loan records             |

## Third Normal Form (3NF) Compliance

**1NF:** All attributes are atomic, every table has a primary key.

**2NF:** No partial dependencies (all non-key attributes depend on the full PK).

**3NF:** No transitive dependencies:
- `Equipment.location_id` → references Locations table (not stored redundantly)
- `Loans` only stores FKs; equipment name and user name live in their own tables
- `lab_name` lives only in Locations, not duplicated in Equipment

## Entity Descriptions

### Locations
Represents a physical laboratory room. A location can house many equipment items.

### Equipment
Represents an individual piece of lab equipment. Each item belongs to exactly one
location and can be loaned many times over its lifetime.

### Users
Represents a person who can borrow equipment (student, researcher, faculty, staff).

### Loans
Junction entity that records a borrowing event. A NULL `return_date` means the item
is still out on loan. A non-NULL `return_date` marks the item as returned.
