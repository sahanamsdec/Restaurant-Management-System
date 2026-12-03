-- Restaurant Operations System - MySQL schema (InnoDB)
-- Hibernate (ddl-auto=update) creates the same tables automatically;
-- this script is provided for submission and for creating the schema manually.

CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

CREATE TABLE IF NOT EXISTS menu_category (
    category_id   BIGINT       NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description   VARCHAR(255),
    active        TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (category_id),
    CONSTRAINT uq_category_name UNIQUE (category_name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS menu_item (
    menu_item_id        BIGINT         NOT NULL AUTO_INCREMENT,
    item_code           VARCHAR(30)    NOT NULL,
    item_name           VARCHAR(120)   NOT NULL,
    category_id         BIGINT         NOT NULL,
    price               DECIMAL(10,2)  NOT NULL,
    dietary_label       VARCHAR(50),
    availability_status VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
    PRIMARY KEY (menu_item_id),
    CONSTRAINT uq_item_code UNIQUE (item_code),
    CONSTRAINT fk_item_category FOREIGN KEY (category_id) REFERENCES menu_category (category_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dining_table (
    table_id         BIGINT      NOT NULL AUTO_INCREMENT,
    table_number     VARCHAR(20) NOT NULL,
    seating_capacity INT         NOT NULL,
    section_name     VARCHAR(50),
    table_status     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (table_id),
    CONSTRAINT uq_table_number UNIQUE (table_number)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer (
    customer_id BIGINT       NOT NULL AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    phone       VARCHAR(15)  NOT NULL,
    email       VARCHAR(120),
    notes       VARCHAR(255),
    PRIMARY KEY (customer_id),
    CONSTRAINT uq_customer_phone UNIQUE (phone)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reservation (
    reservation_id   BIGINT      NOT NULL AUTO_INCREMENT,
    reservation_code VARCHAR(30) NOT NULL,
    customer_id      BIGINT      NOT NULL,
    table_id         BIGINT      NOT NULL,
    reservation_date DATE        NOT NULL,
    start_time       TIME        NOT NULL,
    end_time         TIME        NOT NULL,
    guest_count      INT         NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    special_request  VARCHAR(255),
    PRIMARY KEY (reservation_id),
    CONSTRAINT uq_reservation_code UNIQUE (reservation_code),
    CONSTRAINT fk_res_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
    CONSTRAINT fk_res_table    FOREIGN KEY (table_id)    REFERENCES dining_table (table_id)
) ENGINE=InnoDB;

-- ER summary (one-to-many):
--   menu_category 1 --- * menu_item
--   customer      1 --- * reservation
--   dining_table  1 --- * reservation
