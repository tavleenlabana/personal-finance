CREATE DATABASE IF NOT EXISTS expense_tracker;
USE expense_tracker;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) DEFAULT '',
    avatar MEDIUMBLOB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    type ENUM('INCOME', 'EXPENSE') NOT NULL,
    UNIQUE (name, type)
);

CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category_id INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    note VARCHAR(255) DEFAULT '',
    receipt MEDIUMBLOB,
    txn_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (amount > 0),
    INDEX idx_user_date (user_id, txn_date),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS budgets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category_id INT NOT NULL,
    budget_month TINYINT NOT NULL,
    budget_year SMALLINT NOT NULL,
    limit_amount DECIMAL(12, 2) NOT NULL,
    CHECK (limit_amount > 0),
    UNIQUE (user_id, category_id, budget_month, budget_year),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

INSERT IGNORE INTO categories (name, type) VALUES
    ('Salary', 'INCOME'), ('Freelance', 'INCOME'), ('Business', 'INCOME'), ('Other Income', 'INCOME'),
    ('Food', 'EXPENSE'), ('Transport', 'EXPENSE'), ('Shopping', 'EXPENSE'), ('Utilities', 'EXPENSE'),
    ('Health', 'EXPENSE'), ('Entertainment', 'EXPENSE'), ('Education', 'EXPENSE'), ('Rent', 'EXPENSE'),
    ('Other', 'EXPENSE');
