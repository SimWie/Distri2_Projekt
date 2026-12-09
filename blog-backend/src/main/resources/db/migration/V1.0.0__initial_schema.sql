-- Initiale Tabellenstruktur fuer die Blog-Applikation
CREATE TABLE Blog (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255),
    content TEXT,
    valid BOOLEAN NOT NULL DEFAULT FALSE,
    validationDate DATETIME(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
