CREATE TABLE users (
                       username VARCHAR(50) PRIMARY KEY,
                       password VARCHAR(200) NOT NULL,
                       email VARCHAR(200) NOT NULL UNIQUE,
                       first_name VARCHAR(100),
                       last_name VARCHAR(100),
                       role VARCHAR(20) NOT NULL
);

-- Тестовые пользователи (пароли: adminpass, userpass)
INSERT INTO users(username,password,email,first_name,last_name,role) VALUES
                                                                         ('admin', '$2b$10$M9USNQrrmOmUuKGBmZk3LuDwJnpelWmZxPfs8HmYVhsTN9J10qelC', 'admin@example.com', 'Admin', 'User', 'ROLE_ADMIN'),
                                                                         ('john',  '$2b$10$h2Qa3pdOmHCDkdt3EyR10OjTflMFM5cTYy9g28GJdiGpDaG5hSlD2', 'john@example.com', 'John', 'Doe', 'ROLE_USER');
