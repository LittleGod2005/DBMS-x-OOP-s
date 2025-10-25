-- ==========================================================
-- DATABASE SCHEMA FOR LIBRARY MANAGEMENT SYSTEM (LMS)
-- User: DBMSxOOP / 8JUNE2005
-- Oracle 10g Compatible
-- ==========================================================

-- Drop existing objects (optional cleanup)
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Book_Record CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE Admin CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE Login CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE Book CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE User_LMS CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP SEQUENCE Book_Record_Seq';
EXCEPTION
    WHEN OTHERS THEN NULL;
END;
/
------------------------------------------------------------

-- USER TABLE
CREATE TABLE User_LMS (
    library_id VARCHAR2(20) PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    mobile_no VARCHAR2(15),
    address VARCHAR2(255),
    branch VARCHAR2(50),
    no_of_books_issued NUMBER DEFAULT 0
);

------------------------------------------------------------

-- BOOK TABLE
CREATE TABLE Book (
    book_barcode_no VARCHAR2(20) PRIMARY KEY,
    title VARCHAR2(200) NOT NULL,
    author VARCHAR2(100) NOT NULL,
    place VARCHAR2(100),
    genre VARCHAR2(50),
    status VARCHAR2(50) NOT NULL
);

------------------------------------------------------------

-- LOGIN TABLE
CREATE TABLE Login (
    login_id VARCHAR2(20) PRIMARY KEY,
    password VARCHAR2(100) NOT NULL
);

------------------------------------------------------------

-- ADMIN TABLE
CREATE TABLE Admin (
    admin_id VARCHAR2(20) PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    phone_no VARCHAR2(15),
    CONSTRAINT fk_admin_login FOREIGN KEY (admin_id) REFERENCES Login(login_id)
);

------------------------------------------------------------

-- BOOK RECORD TABLE
CREATE TABLE Book_Record (
    record_id NUMBER PRIMARY KEY,
    total_books_available NUMBER,
    updated_record VARCHAR2(255),
    deleted_record VARCHAR2(255),
    add_record VARCHAR2(255),
    admin_id VARCHAR2(20),
    CONSTRAINT fk_book_record_admin FOREIGN KEY (admin_id) REFERENCES Admin(admin_id)
);

------------------------------------------------------------

-- SEQUENCE FOR BOOK_RECORD
CREATE SEQUENCE Book_Record_Seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

------------------------------------------------------------

-- TRIGGER FOR BOOK_RECORD
CREATE OR REPLACE TRIGGER Book_Record_Trg
BEFORE INSERT ON Book_Record
FOR EACH ROW
BEGIN
    SELECT Book_Record_Seq.NEXTVAL INTO :NEW.record_id FROM dual;
END;
/
------------------------------------------------------------

-- INSERT LOGIN USERS
INSERT INTO Login (login_id, password) VALUES ('Atharva', 'Dypatil@123');
INSERT INTO Login (login_id, password) VALUES ('Paras', 'Dypatil@123');
INSERT INTO Login (login_id, password) VALUES ('Devashish_2006', 'Dypatil@123');
INSERT INTO Login (login_id, password) VALUES ('Riya', 'Riya@123');
INSERT INTO Login (login_id, password) VALUES ('Aarav', 'Aarav@123');

------------------------------------------------------------

-- INSERT USERS
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Atharva', 'Atharva Gharat', '8369168808', '08, Valorant', 'Computer Science', 1);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Paras', 'Paras Jain', '9898998899', '05, Nerul', 'IT', 2);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Devashish_2006', 'Devashish Bobby', '9619085285', '03, Kharghar', 'ENTC', 0);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Riya', 'Riya Sharma', '9823451234', '06, Airoli', 'Mechanical', 1);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Aarav', 'Aarav Patel', '9891236547', '07, Panvel', 'Civil', 3);

------------------------------------------------------------

-- INSERT BOOKS
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B001', 'The Hitchhiker''s Guide to the Galaxy', 'Douglas Adams', 'Maharashtra', 'Science Fiction', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B002', 'Dune', 'Frank Herbert', 'Bihar', 'Adventure', 'Issued');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B003', 'To Kill a Mockingbird', 'Harper Lee', 'Delhi', 'Drama', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B004', '1984', 'George Orwell', 'Maharashtra', 'Political Fiction', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B005', 'Pride and Prejudice', 'Jane Austen', 'Rajasthan', 'Romance', 'Issued');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B006', 'The Hobbit', 'J.R.R. Tolkien', 'Gujarat', 'Fantasy', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B007', 'The Alchemist', 'Paulo Coelho', 'Pune', 'Philosophical', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B008', 'The Shining', 'Stephen King', 'Chennai', 'Horror', 'Issued');

------------------------------------------------------------

-- INSERT ADMINS
INSERT INTO Admin (admin_id, name, phone_no)
VALUES ('Devashish_2006', 'Devashish Bobby', '9619085285');
INSERT INTO Admin (admin_id, name, phone_no)
VALUES ('Atharva', 'Atharva Gharat', '8369168808');

------------------------------------------------------------

-- INSERT BOOK RECORDS
INSERT INTO Book_Record (total_books_available, updated_record, deleted_record, add_record, admin_id)
VALUES (8, 'Updated book B001 details', NULL, NULL, 'Devashish_2006');
INSERT INTO Book_Record (total_books_available, updated_record, deleted_record, add_record, admin_id)
VALUES (7, NULL, 'Deleted book B002', NULL, 'Atharva');

COMMIT;
-- ==========================================================
-- DATABASE SCHEMA FOR LIBRARY MANAGEMENT SYSTEM (LMS)
-- User: DBMSxOOP / 8JUNE2005
-- Oracle 10g Compatible
-- ==========================================================

BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Book_Record CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE Admin CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE Login CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE Book CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE User_LMS CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP SEQUENCE Book_Record_Seq';
EXCEPTION
    WHEN OTHERS THEN NULL;
END;
/
------------------------------------------------------------

CREATE TABLE User_LMS (
    library_id VARCHAR2(20) PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    mobile_no VARCHAR2(15),
    address VARCHAR2(255),
    branch VARCHAR2(50),
    no_of_books_issued NUMBER DEFAULT 0
);

------------------------------------------------------------

CREATE TABLE Book (
    book_barcode_no VARCHAR2(20) PRIMARY KEY,
    title VARCHAR2(200) NOT NULL,
    author VARCHAR2(100) NOT NULL,
    place VARCHAR2(100),
    genre VARCHAR2(50),
    status VARCHAR2(50) NOT NULL
);

------------------------------------------------------------

CREATE TABLE Login (
    login_id VARCHAR2(20) PRIMARY KEY,
    password VARCHAR2(100) NOT NULL
);

------------------------------------------------------------

CREATE TABLE Admin (
    admin_id VARCHAR2(20) PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    phone_no VARCHAR2(15),
    CONSTRAINT fk_admin_login FOREIGN KEY (admin_id) REFERENCES Login(login_id)
);

------------------------------------------------------------

CREATE TABLE Book_Record (
    record_id NUMBER PRIMARY KEY,
    total_books_available NUMBER,
    updated_record VARCHAR2(255),
    deleted_record VARCHAR2(255),
    add_record VARCHAR2(255),
    admin_id VARCHAR2(20),
    CONSTRAINT fk_book_record_admin FOREIGN KEY (admin_id) REFERENCES Admin(admin_id)
);

------------------------------------------------------------

CREATE SEQUENCE Book_Record_Seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

------------------------------------------------------------

CREATE OR REPLACE TRIGGER Book_Record_Trg
BEFORE INSERT ON Book_Record
FOR EACH ROW
BEGIN
    SELECT Book_Record_Seq.NEXTVAL INTO :NEW.record_id FROM dual;
END;
/
------------------------------------------------------------

INSERT INTO Login (login_id, password) VALUES ('Atharva', 'Dypatil@123');
INSERT INTO Login (login_id, password) VALUES ('Paras', 'Dypatil@123');
INSERT INTO Login (login_id, password) VALUES ('Devashish_2006', 'Dypatil@123');
INSERT INTO Login (login_id, password) VALUES ('Riya', 'Riya@123');
INSERT INTO Login (login_id, password) VALUES ('Aarav', 'Aarav@123');

------------------------------------------------------------

INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Atharva', 'Atharva Gharat', '8369168808', '08, Valorant', 'Computer Science', 1);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Paras', 'Paras Jain', '9898998899', '05, Nerul', 'IT', 2);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Devashish_2006', 'Devashish Bobby', '9619085285', '03, Kharghar', 'ENTC', 0);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Riya', 'Riya Sharma', '9823451234', '06, Airoli', 'Mechanical', 1);
INSERT INTO User_LMS (library_id, name, mobile_no, address, branch, no_of_books_issued)
VALUES ('Aarav', 'Aarav Patel', '9891236547', '07, Panvel', 'Civil', 3);

------------------------------------------------------------

INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B001', 'The Hitchhiker''s Guide to the Galaxy', 'Douglas Adams', 'Maharashtra', 'Science Fiction', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B002', 'Dune', 'Frank Herbert', 'Bihar', 'Science Fiction', 'Issued');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B003', 'To Kill a Mockingbird', 'Harper Lee', 'Delhi', 'Drama', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B004', '1984', 'George Orwell', 'Maharashtra', 'Dystopian', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B005', 'Pride and Prejudice', 'Jane Austen', 'Rajasthan', 'Romance', 'Issued');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B006', 'The Hobbit', 'J.R.R. Tolkien', 'Gujarat', 'Fantasy', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B007', 'The Alchemist', 'Paulo Coelho', 'Pune', 'Philosophical', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B008', 'The Shining', 'Stephen King', 'Chennai', 'Horror', 'Issued');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B009', 'Clean Code', 'Robert C. Martin', 'Mumbai', 'Programming', 'Available');
INSERT INTO Book (book_barcode_no, title, author, place, genre, status)
VALUES ('B010', 'Effective Java', 'Joshua Bloch', 'Mumbai', 'Programming', 'Available');

------------------------------------------------------------

INSERT INTO Admin (admin_id, name, phone_no)
VALUES ('Devashish_2006', 'Devashish Bobby', '9619085285');
INSERT INTO Admin (admin_id, name, phone_no)
VALUES ('Atharva', 'Atharva Gharat', '8369168808');

------------------------------------------------------------

INSERT INTO Book_Record (total_books_available, updated_record, deleted_record, add_record, admin_id)
VALUES (10, 'Initial load', NULL, 'Added initial books', 'Devashish_2006');

COMMIT;
