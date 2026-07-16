CREATE TABLE category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    icon_emoji VARCHAR(255),
    description TEXT,
    parent_id BIGINT,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    segment VARCHAR(50),
    city VARCHAR(100),
    order_count INT DEFAULT 0,
    joined_date TIMESTAMP,
    purchase_pattern VARCHAR(255)
);

CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    brand VARCHAR(255),
    category_id BIGINT,
    price DECIMAL(10, 2),
    image_url VARCHAR(500),
    avg_rating DECIMAL(3, 2),
    unit_size VARCHAR(50),
    FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE TABLE order_ (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    order_date TIMESTAMP,
    total_amount DECIMAL(10, 2),
    status VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

CREATE TABLE order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    product_id BIGINT,
    quantity INT,
    price DECIMAL(10, 2),
    FOREIGN KEY (order_id) REFERENCES order_(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

CREATE TABLE review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source VARCHAR(100),
    raw_text TEXT,
    cleaned_text TEXT,
    rating INT,
    review_date TIMESTAMP,
    language VARCHAR(10),
    is_processed BOOLEAN DEFAULT FALSE
);

CREATE TABLE review_source (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255),
    url VARCHAR(500),
    last_scraped TIMESTAMP
);

CREATE TABLE analysis_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255),
    generated_at TIMESTAMP,
    total_reviews_analyzed INT,
    summary TEXT,
    status VARCHAR(50)
);

CREATE TABLE review_insight (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT,
    theme VARCHAR(255),
    insight_text TEXT,
    supporting_quotes TEXT,
    sentiment VARCHAR(20),
    confidence DECIMAL(3, 2),
    category_relevance VARCHAR(255),
    FOREIGN KEY (report_id) REFERENCES analysis_report(id)
);

CREATE TABLE recommendation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    category_id BIGINT,
    reasoning TEXT,
    confidence_score DECIMAL(3, 2),
    social_proof_text TEXT,
    was_accepted BOOLEAN,
    created_at TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE TABLE interview (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    participant_name VARCHAR(255),
    participant_segment VARCHAR(100),
    city VARCHAR(100),
    interview_date TIMESTAMP,
    key_takeaways TEXT
);

CREATE TABLE interview_insight (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    interview_id BIGINT,
    insight_type VARCHAR(100),
    description TEXT,
    quote TEXT,
    FOREIGN KEY (interview_id) REFERENCES interview(id)
);
