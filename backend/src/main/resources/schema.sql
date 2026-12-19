CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(10) NOT NULL CHECK (role IN ('ADMIN','STAFF')),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS business_profile (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL, address VARCHAR(300), gstin VARCHAR(20),
  phone VARCHAR(20), email VARCHAR(100)
);
CREATE TABLE IF NOT EXISTS product_categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL UNIQUE, category_id BIGINT,
  unit VARCHAR(20) NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (category_id) REFERENCES product_categories(id)
);
CREATE TABLE IF NOT EXISTS hostels (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL, address VARCHAR(300), warden_name VARCHAR(100),
  contact VARCHAR(20), active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE IF NOT EXISTS tenders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_no VARCHAR(50) NOT NULL UNIQUE, hostel_id BIGINT NOT NULL,
  start_date DATE NOT NULL, end_date DATE NOT NULL,
  status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','CLOSED')),
  CHECK (end_date >= start_date),
  FOREIGN KEY (hostel_id) REFERENCES hostels(id)
);
CREATE TABLE IF NOT EXISTS tender_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
  tender_quantity DECIMAL(12,2) NOT NULL CHECK (tender_quantity > 0),
  UNIQUE (tender_id, product_id),
  FOREIGN KEY (tender_id) REFERENCES tenders(id),
  FOREIGN KEY (product_id) REFERENCES products(id)
);
CREATE TABLE IF NOT EXISTS rate_history (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL, tender_id BIGINT NULL,
  rate DECIMAL(12,2) NOT NULL CHECK (rate >= 0),
  effective_from DATE NOT NULL, effective_to DATE NULL,
  created_by BIGINT, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_rate_lookup (product_id, tender_id, effective_from),
  FOREIGN KEY (product_id) REFERENCES products(id),
  FOREIGN KEY (tender_id) REFERENCES tenders(id),
  FOREIGN KEY (created_by) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS bills (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  bill_no VARCHAR(40) NOT NULL UNIQUE, bill_date DATE NOT NULL,
  hostel_id BIGINT NOT NULL, tender_id BIGINT NOT NULL,
  total_amount DECIMAL(14,2) NOT NULL,
  receipt_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
    CHECK (receipt_status IN ('PENDING','RECEIVED','PARTIALLY_RECEIVED')),
  received_date DATE NULL, receiver_name VARCHAR(100), receipt_remarks VARCHAR(300),
  created_by BIGINT, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_bill_date (bill_date), INDEX idx_bill_status (receipt_status),
  FOREIGN KEY (hostel_id) REFERENCES hostels(id),
  FOREIGN KEY (tender_id) REFERENCES tenders(id),
  FOREIGN KEY (created_by) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS bill_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  bill_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
  billed_quantity DECIMAL(12,2) NOT NULL CHECK (billed_quantity > 0),
  rate DECIMAL(12,2) NOT NULL, amount DECIMAL(14,2) NOT NULL,
  received_quantity DECIMAL(12,2) NULL CHECK (received_quantity >= 0),
  FOREIGN KEY (bill_id) REFERENCES bills(id),
  FOREIGN KEY (product_id) REFERENCES products(id)
);
CREATE TABLE IF NOT EXISTS supplies (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id BIGINT NOT NULL, hostel_id BIGINT NOT NULL,
  supply_date DATE NOT NULL, bill_id BIGINT NULL, notes VARCHAR(300),
  INDEX idx_supply_date (supply_date),
  FOREIGN KEY (tender_id) REFERENCES tenders(id),
  FOREIGN KEY (hostel_id) REFERENCES hostels(id),
  FOREIGN KEY (bill_id) REFERENCES bills(id)
);
CREATE TABLE IF NOT EXISTS supply_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  supply_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
  quantity DECIMAL(12,2) NOT NULL CHECK (quantity > 0),
  rate_applied DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (supply_id) REFERENCES supplies(id),
  FOREIGN KEY (product_id) REFERENCES products(id)
);
