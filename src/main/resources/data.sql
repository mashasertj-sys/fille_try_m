-- Тестовые данные
INSERT INTO clients (name, email, created_at) VALUES
('Иван Иванов', 'ivan@example.com', NOW()),
('Мария Петрова', 'maria@example.com', NOW());

INSERT INTO accounts (client_id, account_number, balance, currency, is_active, created_at) VALUES
(1, 'RU00000000000001', 10000.00, 'RUB', true, NOW()),
(1, 'RU00000000000002', 5000.00, 'RUB', true, NOW()),
(2, 'RU00000000000003', 20000.00, 'RUB', true, NOW());

INSERT INTO cards (account_id, card_number, holder_name, expiry_date, cvv, is_active, created_at) VALUES
(1, '4111111111111111', 'IVAN IVANOV', '2028-12-31', '123', true, NOW()),
(3, '5555555555554444', 'MARIA PETROVA', '2029-06-30', '456', true, NOW());

INSERT INTO transactions (from_account_id, to_account_id, amount, currency, description, status, created_at) VALUES
(1, 3, 1000.00, 'RUB', 'Подарок', 'COMPLETED', NOW());