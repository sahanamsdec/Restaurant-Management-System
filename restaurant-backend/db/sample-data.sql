USE restaurant_db;

INSERT INTO menu_category (category_name, description, active) VALUES
 ('Starters', 'Light bites to begin the meal', 1),
 ('Main Course', 'Rice, breads and curries', 1),
 ('Desserts', 'Sweet endings', 1),
 ('Beverages', 'Hot and cold drinks', 1);

INSERT INTO menu_item (item_code, item_name, category_id, price, dietary_label, availability_status) VALUES
 ('ST001', 'Paneer Tikka',      1, 220.00, 'VEG',     'AVAILABLE'),
 ('ST002', 'Chicken 65',        1, 260.00, 'NON_VEG', 'AVAILABLE'),
 ('MC001', 'Veg Biryani',       2, 240.00, 'VEG',     'AVAILABLE'),
 ('MC002', 'Butter Chicken',    2, 340.00, 'NON_VEG', 'AVAILABLE'),
 ('DS001', 'Gulab Jamun',       3,  90.00, 'VEG',     'AVAILABLE'),
 ('BV001', 'Filter Coffee',     4,  60.00, 'VEG',     'AVAILABLE');

INSERT INTO dining_table (table_number, seating_capacity, section_name, table_status) VALUES
 ('T1', 2, 'Window', 'ACTIVE'),
 ('T2', 4, 'Window', 'ACTIVE'),
 ('T3', 4, 'Main Hall', 'ACTIVE'),
 ('T4', 6, 'Main Hall', 'ACTIVE'),
 ('T5', 8, 'Private', 'ACTIVE');

INSERT INTO customer (customer_name, phone, email, notes) VALUES
 ('Asha Rao',   '9876543210', 'asha@example.com',  'Prefers window seating'),
 ('Rahul Mehta','9123456780', 'rahul@example.com', NULL);
