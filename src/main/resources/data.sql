-- 内置测试用户: admin / 123456
INSERT INTO users (username, phone, password, api_key, api_key_expire_at, max_input_tokens, max_output_tokens, created_at, updated_at)
SELECT 'admin', '13800000000', '$2a$10$p7buMIhwqEQXQcGvM6PluuqJ.guWpkzz0NWqZet587q8rOc1fM2VK', 'sk-testadmin123456', '2027-12-31 23:59:59', 8192, 4096, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE phone = '13800000000');
