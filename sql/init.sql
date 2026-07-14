CREATE DATABASE IF NOT EXISTS zkzx_test_platform
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

USE zkzx_test_platform;
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS business (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  description TEXT,
  sort_order INT DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_name (name),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS test_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  business_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  description TEXT,
  sort_order INT DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_business (business_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `reference` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(200) NOT NULL,
  type VARCHAR(50) NOT NULL,
  code VARCHAR(100),
  publisher VARCHAR(100),
  publish_date DATE,
  implement_date DATE,
  description TEXT,
  content LONGTEXT,
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_type (type),
  KEY idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tool (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(200) NOT NULL,
  type VARCHAR(100),
  version VARCHAR(100),
  copyright_name VARCHAR(200),
  copyright_no VARCHAR(100),
  description TEXT,
  functions TEXT,
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_type (type),
  KEY idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS attachment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  owner_type VARCHAR(50) NOT NULL,
  owner_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  file_url VARCHAR(500) NOT NULL,
  file_type VARCHAR(50),
  file_size BIGINT,
  sort_order INT DEFAULT 0,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_owner (owner_type, owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS test_item_reference (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  test_item_id BIGINT NOT NULL,
  reference_id BIGINT NOT NULL,
  UNIQUE KEY uk_test_reference (test_item_id, reference_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS test_item_tool (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  test_item_id BIGINT NOT NULL,
  tool_id BIGINT NOT NULL,
  UNIQUE KEY uk_test_tool (test_item_id, tool_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL,
  password VARCHAR(255) NOT NULL,
  real_name VARCHAR(100),
  role VARCHAR(20) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO business (name, description, sort_order, status)
SELECT '软件测试', '软件测试业务体系', 1, 1 WHERE NOT EXISTS (SELECT 1 FROM business WHERE name='软件测试');
INSERT INTO business (name, description, sort_order, status)
SELECT '安全服务', '安全服务业务体系', 2, 1 WHERE NOT EXISTS (SELECT 1 FROM business WHERE name='安全服务');
INSERT INTO business (name, description, sort_order, status)
SELECT '商用密码', '商用密码业务体系', 3, 1 WHERE NOT EXISTS (SELECT 1 FROM business WHERE name='商用密码');
INSERT INTO business (name, description, sort_order, status)
SELECT '检测认证服务', '检测认证服务业务体系', 4, 1 WHERE NOT EXISTS (SELECT 1 FROM business WHERE name='检测认证服务');
INSERT INTO business (name, description, sort_order, status)
SELECT '综合服务', '综合服务预留业务', 5, 1 WHERE NOT EXISTS (SELECT 1 FROM business WHERE name='综合服务');

INSERT INTO `user` (username, password, real_name, role, status)
SELECT 'admin', '$2a$10$b.h1dQWGOIVZZEPyJN8OB.sCPG7zEgKquRh8YSTH/8iuxNaHFPdGi', '管理员', 'admin', 1
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE username='admin');
