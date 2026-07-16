-- Categories
INSERT INTO category (id, name, slug, icon_emoji, description, is_active) VALUES
(1, 'Groceries', 'groceries', '🍞', 'Everyday staples', true),
(2, 'Snacks & Beverages', 'snacks-beverages', '🍪', 'Chips, biscuits, and cool drinks', true),
(3, 'Personal Care', 'personal-care', '🧴', 'Skin, hair, and body care', true),
(4, 'Household Essentials', 'household-essentials', '🧹', 'Cleaning supplies and more', true),
(5, 'Pet Supplies', 'pet-supplies', '🐶', 'Food and toys for pets', true);

-- Users
INSERT INTO user (id, name, email, segment, city, order_count, joined_date) VALUES
(1, 'Aarti', 'aarti@example.com', 'HABITUAL_REORDERER', 'Bangalore', 12, CURRENT_TIMESTAMP),
(2, 'Rohan', 'rohan@example.com', 'CURIOUS_CAUTIOUS', 'Mumbai', 4, CURRENT_TIMESTAMP),
(3, 'Karan', 'karan@example.com', 'POWER_BROWSER', 'Delhi NCR', 25, CURRENT_TIMESTAMP);




