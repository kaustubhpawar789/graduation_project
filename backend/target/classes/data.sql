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

-- Reviews
INSERT INTO review (id, source, raw_text, cleaned_text, rating, review_date, is_processed) VALUES
(1, 'Play Store', 'I just keep ordering the same groceries every week. I wish it was easier to see what else is good.', 'I just keep ordering the same groceries every week. I wish it was easier to see what else is good.', 3, CURRENT_TIMESTAMP, false),
(2, 'App Store', 'Didn''t know Instamart had personal care products! Found my face wash by accident.', 'Didnt know Instamart had personal care products! Found my face wash by accident.', 4, CURRENT_TIMESTAMP, false),
(3, 'Twitter', 'How do I know if this new brand of chips is any good? Need reviews.', 'How do I know if this new brand of chips is any good? Need reviews.', 3, CURRENT_TIMESTAMP, false),
(4, 'Play Store', 'I use Amazon for non-grocery items because I trust the reviews there more.', 'I use Amazon for non-grocery items because I trust the reviews there more.', 2, CURRENT_TIMESTAMP, false),
(5, 'App Store', 'Discovered pet food on Instamart — so convenient! Now I get my dog food with groceries.', 'Discovered pet food on Instamart  so convenient! Now I get my dog food with groceries.', 5, CURRENT_TIMESTAMP, false);

-- Interviews
INSERT INTO interview (id, participant_name, participant_segment, city, interview_date, key_takeaways) VALUES
(1, 'Aarti', 'Habitual Reorderer', 'Bangalore', CURRENT_TIMESTAMP, 'Sticks to familiar categories out of convenience and fear of wasting money on bad products.'),
(2, 'Rohan', 'Curious But Cautious', 'Mumbai', CURRENT_TIMESTAMP, 'Willing to try new things but needs strong social proof and detailed descriptions first.');

-- Interview Insights
INSERT INTO interview_insight (id, interview_id, insight_type, description, quote) VALUES
(1, 1, 'Discovery Friction', 'Users find it hard to browse new categories when they are in a hurry to checkout staples.', 'I just want to get my groceries and leave, I don''t have time to see what else is there.'),
(2, 2, 'Trust Deficit', 'Hesitation to try unknown brands in non-grocery categories.', 'I buy my body wash on Amazon because I can read 1000 reviews before buying.');
