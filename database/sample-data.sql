USE restaurant_db;
-- Run after starting the backend once (so Hibernate has created tables).
INSERT INTO menu_category (category_name, description, active) VALUES
('Starters','Appetizers and small plates',true),('Main Course','Main dishes',true),('Desserts','Sweet dishes',true);
INSERT INTO dining_table (table_number, seating_capacity, section_name, table_status) VALUES
('T1',2,'Indoor','ACTIVE'),('T2',4,'Indoor','ACTIVE'),('T3',6,'Outdoor','ACTIVE'),('T4',4,'Window','ACTIVE');
