====================================================================
  LABORATORY EQUIPMENT TRACKING SYSTEM
  Quick-Start Guide for New Users
====================================================================

  What does this app do?
  ----------------------
  This program helps you keep track of laboratory equipment —
  where each item is stored, who has borrowed it, and when it
  is due back. Everything is saved automatically so your data
  is there the next time you open it.


====================================================================
  WHAT YOU NEED TO INSTALL  (before using for the first time)
====================================================================

  This application requires Java to be installed on your computer.
  Everything else is included — no database server, no extra tools.

  ----------------------------------------------------------------
  JAVA JDK 17  (free download)
  ----------------------------------------------------------------

  OPTION A — Eclipse Temurin (recommended, no account needed)
  -----------------------------------------------------------
  Download page:
    https://adoptium.net/temurin/releases/?version=17

  Steps:
    1. Go to the link above.
    2. Make sure these filters are set:
         Version   : 17 - LTS
         OS        : Windows
         Arch      : x64
         Package   : JDK
    3. Click the  .msi  button to download the installer.
    4. Open the downloaded file (it will be named something like
         OpenJDK17U-jdk_x64_windows_...msi).
    5. Click  Next  through the installer.
       On the "Custom Setup" screen make sure
         "Add to PATH"  and  "Set JAVA_HOME"  are both enabled
       (they are enabled by default — just leave them ticked).
    6. Click  Install, then  Finish.

  OPTION B — Oracle JDK 17 (requires a free Oracle account)
  ----------------------------------------------------------
  Download page:
    https://www.oracle.com/java/technologies/downloads/#java17

  Steps:
    1. Go to the link above.
    2. Under the  Windows  tab, click the  x64 Installer  link
       (file ends in  .exe).
    3. Sign in or create a free Oracle account if prompted.
    4. Run the downloaded installer and follow the on-screen steps.

  ----------------------------------------------------------------
  HOW TO CHECK JAVA IS INSTALLED CORRECTLY
  ----------------------------------------------------------------
    1. Press  Windows + R, type  cmd, press Enter.
    2. In the black window that opens, type:
         java -version
       and press Enter.
    3. You should see something like:
         java version "17.0.x" ...
       If you see that, Java is ready.
    4. Close the window.

  ----------------------------------------------------------------
  NO OTHER SOFTWARE IS NEEDED
  ----------------------------------------------------------------
  The app uses an embedded database (H2) that is bundled inside
  the program itself. You do NOT need to install:
    - SQL Server
    - MySQL
    - Any database software
    - Maven or any build tools (build.bat handles everything)


====================================================================
  STEP 1 — OPEN THE APPLICATION
====================================================================

  If the app has already been set up on this computer:

    Double-click   run.bat
    (it is in this folder)

  The program window will open in a few seconds.
  You do NOT need to install anything or set up a database.

  ----------------------------------------------------------------
  If run.bat says "LabTracker.jar not found":
    You need to build it first (one-time setup).
    See the SETUP FOR NEW COMPUTERS section at the bottom.
  ----------------------------------------------------------------


====================================================================
  STEP 2 — THE MAIN WINDOW
====================================================================

  When the app opens you will see a window with five tabs:

    [ Equipment ]  [ Locations ]  [ Users ]  [ Loans ]  [ Reports ]

  Click any tab to switch to that section.
  Each section shows a table of records with buttons below it.

  The basic buttons work the same everywhere:

    Add       Opens a small form — fill it in and click Save.
    Edit      Click a row to select it, then click Edit.
    Delete    Click a row to select it, then click Delete.
              You will be asked to confirm before anything is deleted.
    Refresh   Reloads the table in case it looks out of date.


====================================================================
  STEP 3 — COMMON TASKS
====================================================================

  --- HOW TO ADD A NEW PIECE OF EQUIPMENT ---

  1. Click the  Equipment  tab.
  2. Click  Add.
  3. Fill in:
       Name      — e.g.  Microscope Model X
       Category  — e.g.  Microscopy
       Status    — choose  Available  (it has not been borrowed yet)
       Location  — choose the lab room it is stored in
  4. Click  Save.
  The new item appears in the table straight away.

  TIP: You need at least one Location before you can add equipment.
       If the Location list is empty, go to the Locations tab first
       and add a lab room.


  --- HOW TO RECORD THAT SOMEONE BORROWED EQUIPMENT ---

  1. Click the  Loans  tab.
  2. Click  Borrow.
  3. In the form that opens:
       Equipment  — pick the item from the list
                    (only items marked Available are shown)
       Borrower   — pick the person from the list
       Borrow Date — today's date is filled in automatically;
                     change it if needed (format: YYYY-MM-DD)
  4. Click  Borrow.
  The loan is saved and the equipment status changes to "On Loan"
  automatically. You can check this in the Equipment tab.

  TIP: If the person is not in the Borrower list, go to the
       Users tab first and add them.


  --- HOW TO RECORD THAT EQUIPMENT HAS BEEN RETURNED ---

  1. Click the  Loans  tab.
  2. Find the loan record for the item being returned.
     (Tick "Show active loans only" to hide old records.)
  3. Click that row to select it.
  4. Click  Return.
  5. Confirm or change the return date, then press OK.
  The loan is closed and the equipment status changes back
  to "Available" automatically.


  --- HOW TO UPDATE AN EQUIPMENT RECORD ---

  1. Click the  Equipment  tab.
  2. Click the row you want to change.
  3. Click  Edit.
  4. Update any of the fields and click  Save.


  --- HOW TO SEE WHO HAS WHAT RIGHT NOW ---

  1. Click the  Loans  tab.
  2. Tick the checkbox  "Show active loans only".
  The table will show only items that have not been returned yet,
  including the borrower's name and how long they have had it.

  OR run Report 2 (see Reports section below) for a cleaner view.


  --- HOW TO ADD A USER (STUDENT, STAFF, ETC.) ---

  1. Click the  Users  tab.
  2. Click  Add.
  3. Enter the person's name.
  4. Select their role:
       Student  /  Researcher  /  Faculty  /  Staff
  5. Click  Save.


  --- HOW TO ADD A LAB LOCATION ---

  1. Click the  Locations  tab.
  2. Click  Add.
  3. Type the name of the lab room — e.g.  Biology Lab A
  4. Click  OK.


====================================================================
  STEP 4 — REPORTS
====================================================================

  Click the  Reports  tab to generate summaries.

  1. Click the dropdown and choose a report:

       Report 1 — Most Borrowed Equipment
         Shows which items have been borrowed the most times.
         Useful for spotting high-demand equipment.

       Report 2 — Equipment Currently On Loan
         Lists every item that has not been returned yet,
         who has it, and how many days it has been out.

       Report 3 — Loans Per User
         Shows how many times each person has borrowed equipment
         and how many loans are still active.

       Report 4 — Inventory by Location
         Counts how many items in each lab are Available,
         On Loan, or Under Maintenance.

  2. Click  Run Report.
     The results appear in the table below.


====================================================================
  THINGS TO KNOW
====================================================================

  Your data is saved automatically.
    There is no Save button — every Add, Edit, and Delete
    is saved to the database immediately.

  The database file is called  labtrackdb.mv.db
    It is stored in this folder. Back it up regularly by
    copying that file somewhere safe (USB drive, cloud folder).

  Equipment status values:
    Available         — in the lab, ready to be borrowed
    On Loan           — currently borrowed by someone
    Under Maintenance — being repaired or serviced

  User roles:
    Student  /  Researcher  /  Faculty  /  Staff

  Date format:
    Always enter dates as  YYYY-MM-DD
    Example: 18 April 2026 is entered as  2026-04-18

  Want to start fresh?
    Delete the file  labtrackdb.mv.db  and reopen the app.
    A new database with sample data will be created automatically.


====================================================================
  TROUBLESHOOTING
====================================================================

  Nothing happens when I double-click run.bat
    -> Make sure Java is installed on this computer.
       Ask your system administrator to install Java 17.

  The window opens but shows no data
    -> Click the Refresh button on any tab.

  "Delete failed" message when trying to delete equipment
    -> The item still has loan records linked to it.
       Delete its loan records first (Loans tab), then try again.

  "Delete failed" message when trying to delete a location
    -> Equipment is still assigned to that location.
       Move or delete that equipment first, then try again.

  "Delete failed" message when trying to delete a user
    -> The user still has loan records.
       Delete their loan records first, then try again.

  The app says "Cannot open embedded database"
    -> This folder may be read-only.
       Move the whole project folder to your Desktop or Documents
       and try again.

  run.bat says "LabTracker.jar not found"
    -> See the section below.


====================================================================
  SETUP FOR NEW COMPUTERS  (one-time, only if needed)
====================================================================

  You only need this section if  dist\LabTracker.jar  does not exist
  or if you are setting this up on a brand-new computer.

  ----------------------------------------------------------------
  STEP A — Install Java JDK 17
  ----------------------------------------------------------------
  See the "WHAT YOU NEED TO INSTALL" section near the top of this
  file for full instructions and download links.

  Quick link (no account needed):
    https://adoptium.net/temurin/releases/?version=17
    -> Download the Windows x64 .msi installer and run it.

  After installing, verify it worked:
    1. Press Windows + R, type cmd, press Enter.
    2. Type:   java -version   and press Enter.
    3. You should see:  java version "17.0.x"
    4. If yes, continue to Step B.

  ----------------------------------------------------------------
  STEP B — Build the application  (needs internet, one time only)
  ----------------------------------------------------------------
    1. Make sure you are connected to the internet.
       (The build downloads the H2 database file — about 2.5 MB —
        and saves it in the lib\ folder. It will not download again.)
    2. Open this project folder in File Explorer.
    3. Double-click  build.bat
    4. A black window appears and shows progress.
       Wait until you see:
         BUILD SUCCESSFUL
         Output : dist\LabTracker.jar
    5. Press any key to close the window.

  ----------------------------------------------------------------
  STEP C — Run the application
  ----------------------------------------------------------------
    Double-click  run.bat

  The build only needs to run once.
  After that, just double-click run.bat every time you want to use it.


====================================================================
  SOURCE CODE STRUCTURE
====================================================================

  The project follows a layered architecture (Model → DAO → GUI).

  Root folder
  -----------
  build.bat                   Compiles source and packages the JAR
  run.bat                     Launches the application (no console)
  pom.xml                     Maven build file (alternative to build.bat)

  dist\
    LabTracker.jar            Compiled runnable application

  lib\
    h2.jar                    H2 embedded database driver (auto-downloaded)

  sql\                        See SQL FILES section below

  docs\
    ERD.md                    Entity-Relationship Diagram (Crow's Foot)
    DataDictionary.md         Full column-level data dictionary

  src\main\java\com\labtrack\
  ---------------------------------

    Main.java
      Entry point. Initialises the database connection and launches
      the Swing GUI window on the Event Dispatch Thread.

    DatabaseConnection.java
      Singleton that opens and holds the H2 JDBC connection.
      Connection URL, username, and mode settings live here.

    DatabaseInitializer.java
      Runs CREATE TABLE IF NOT EXISTS for all four tables on every
      startup. Also seeds sample data the very first time (when
      tables are empty). Safe to call repeatedly.

    model\
      Plain Java objects (POJOs) that represent one database row each.

      Location.java     Fields: locationId, labName
      Equipment.java    Fields: equipmentId, name, category,
                                status, locationId  (+labName for display)
      User.java         Fields: userId, name, role
      Loan.java         Fields: loanId, equipmentId, userId,
                                borrowDate, returnDate
                                (+equipmentName, userName for display)

    dao\  (Data Access Objects — all SQL lives here)
      LocationDAO.java    CRUD for the Locations table
      EquipmentDAO.java   CRUD for the Equipment table
      UserDAO.java        CRUD for the Users table
      LoanDAO.java        CRUD for the Loans table
                          returnEquipment() uses a transaction to update
                          both the loan and the equipment status atomically
      ReportDAO.java      The four analytical report queries
                          (used by the legacy console menus only)

    gui\  (Swing graphical interface)
      MainFrame.java        JFrame with five JTabbedPane tabs.
                            Passes EquipmentPanel reference to LoanPanel
                            so the Equipment table auto-refreshes after
                            a borrow or return action.

      EquipmentPanel.java   Equipment tab — JTable + Add/Edit/Delete
      LocationPanel.java    Locations tab — JTable + Add/Edit/Delete
      UserPanel.java        Users tab     — JTable + Add/Edit/Delete
      LoanPanel.java        Loans tab     — JTable + Borrow/Return/Delete
                            Includes "Show active loans only" checkbox.
      ReportPanel.java      Reports tab   — dropdown + Run Report button.
                            Executes the selected SQL query directly and
                            builds the JTable columns from ResultSetMetaData.

      EquipmentDialog.java  Modal Add/Edit form for Equipment records.
                            Loads location list from DB into a JComboBox.
      UserDialog.java       Modal Add/Edit form for User records.
      BorrowDialog.java     Modal form for creating a new Loan.
                            Filters equipment list to Available items only.

    menu\  (legacy console interface — not used by the GUI)
      LocationMenu.java, EquipmentMenu.java, UserMenu.java,
      LoanMenu.java, ReportMenu.java


====================================================================
  SQL FILES  (sql\ folder)
====================================================================

  01_create_tables.sql
    SQL Server version of the schema.
    Creates the LabTrackDB database and all four tables with:
      - Primary keys (IDENTITY auto-increment)
      - Foreign key constraints with named constraints
      - CHECK constraints for status and role columns
      - DEFAULT values (status = 'Available', borrow_date = GETDATE())
    Safe to re-run — drops and recreates all tables.
    Use this if you want to deploy on a full SQL Server instance.

  02_insert_data.sql
    SQL Server version of the sample data (DML — INSERT statements).
    Inserts: 5 locations, 6 users, 10 equipment items, 8 loans
    (3 active, 5 returned).
    Run after 01_create_tables.sql.

  03_queries.sql
    SQL Server versions of all report queries plus CRUD examples.
    Includes:
      - Report 1: Most borrowed equipment (GROUP BY + COUNT)
      - Report 2: Currently on loan (WHERE return_date IS NULL)
      - Report 3: Loans per user (GROUP BY + SUM CASE)
      - Bonus:    Inventory by location
      - Commented UPDATE and DELETE examples

  04_h2_portable.sql
    H2 database version of all the above combined into one file.
    Differences from the SQL Server version:
      - No USE / GO statements
      - DEFAULT CURRENT_DATE instead of DEFAULT GETDATE()
      - DATEDIFF('DAY', ...) with quoted unit string
      - DROP TABLE IF EXISTS instead of conditional DROP
    Use this with the H2 Shell tool or H2 Console if you want to
    inspect or reset the database outside the Java application.

    To open the H2 Console:
      java -jar lib\h2.jar
      JDBC URL:  jdbc:h2:./labtrackdb;MODE=MSSQLServer
      User:      sa      Password: (leave blank)


====================================================================
  DATABASE DESIGN  (3NF)
====================================================================

  The system uses four tables in Third Normal Form (3NF).

  3NF means:
    1NF — every column holds one value; every table has a primary key.
    2NF — every non-key column depends on the whole primary key.
    3NF — no column depends on another non-key column (no transitive
          dependencies). Location name lives only in Locations, not
          copied into Equipment. Equipment name lives only in Equipment,
          not copied into Loans.

  Tables and columns
  ------------------

  Locations
    location_id   INT   Primary key, auto-increment
    lab_name      VARCHAR(100)   Name of the laboratory room

  Equipment
    equipment_id  INT   Primary key, auto-increment
    name          VARCHAR(100)   Common name of the item
    category      VARCHAR(50)    Type of equipment
    status        VARCHAR(20)    Available | On Loan | Under Maintenance
    location_id   INT   Foreign key -> Locations(location_id)

  Users
    user_id       INT   Primary key, auto-increment
    name          VARCHAR(100)   Full name of the person
    role          VARCHAR(50)    Student | Researcher | Faculty | Staff

  Loans
    loan_id       INT   Primary key, auto-increment
    equipment_id  INT   Foreign key -> Equipment(equipment_id)
    user_id       INT   Foreign key -> Users(user_id)
    borrow_date   DATE  Date the item was taken out
    return_date   DATE  Date the item was returned (NULL = still on loan)

  Relationships
  -------------
    Locations  (1) ----< (many)  Equipment
    Equipment  (1) ----< (many)  Loans
    Users      (1) ----< (many)  Loans

  One lab room stores many equipment items.
  One equipment item can be borrowed many times (one loan each time).
  One user can have many loans over time.


====================================================================
  ENTITY-RELATIONSHIP DIAGRAM  (Crow's Foot Notation)
====================================================================

    LOCATIONS                    EQUIPMENT
    +------------------+         +-------------------------+
    | PK location_id   | 1     oo| PK equipment_id         |
    |    lab_name      |-------- |    name                 |
    +------------------+         |    category             |
                                  |    status               |
                                  | FK location_id          |
                                  +-------------------------+
                                            |
                                         1  |
                                            | oo
                                  +-------------------------+
    USERS                         |  LOANS                  |
    +------------------+    oo    | PK loan_id              |
    | PK user_id       |--------- | FK equipment_id         |
    |    name          |  1       | FK user_id              |
    |    role          |          |    borrow_date          |
    +------------------+          |    return_date (NULL=out)|
                                  +-------------------------+

  Notation key:
    1    exactly one (the "one" side of a relationship)
    oo   zero or more (the "many" side)
    ||   exactly one, mandatory
    o|   zero or one, optional


====================================================================
  DATA DICTIONARY
====================================================================

  LOCATIONS TABLE
  ---------------
  Column        Type          Constraints         Description
  location_id   INT           PK, IDENTITY(1,1)   Unique lab identifier
  lab_name      VARCHAR(100)  NOT NULL            Name of the laboratory

  EQUIPMENT TABLE
  ---------------
  Column        Type          Constraints                    Description
  equipment_id  INT           PK, IDENTITY(1,1)              Unique item ID
  name          VARCHAR(100)  NOT NULL                       Item name
  category      VARCHAR(50)   NOT NULL                       Item type/group
  status        VARCHAR(20)   NOT NULL, DEFAULT 'Available'  Current state
                              CHECK: Available | On Loan
                                     | Under Maintenance
  location_id   INT           NOT NULL                       FK -> Locations
                              FK -> Locations(location_id)

  USERS TABLE
  -----------
  Column        Type          Constraints                 Description
  user_id       INT           PK, IDENTITY(1,1)           Unique user ID
  name          VARCHAR(100)  NOT NULL                    Full name
  role          VARCHAR(50)   NOT NULL                    User category
                              CHECK: Student | Researcher
                                     | Faculty | Staff

  LOANS TABLE
  -----------
  Column        Type    Constraints                        Description
  loan_id       INT     PK, IDENTITY(1,1)                  Unique loan ID
  equipment_id  INT     NOT NULL, FK -> Equipment           Borrowed item
  user_id       INT     NOT NULL, FK -> Users               Borrower
  borrow_date   DATE    NOT NULL, DEFAULT CURRENT_DATE      Date taken out
  return_date   DATE    NULL                                Date returned;
                                                           NULL = still out
                        CHECK: return_date >= borrow_date

  Indexes and key summary
  -----------------------
  Table       Key type   Column(s)
  Locations   PK         location_id
  Equipment   PK         equipment_id
  Equipment   FK         location_id  -> Locations
  Users       PK         user_id
  Loans       PK         loan_id
  Loans       FK         equipment_id -> Equipment
  Loans       FK         user_id      -> Users

====================================================================
