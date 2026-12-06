CREATE DATABASE IF NOT EXISTS sap;

USE sap;

CREATE TABLE IF NOT EXISTS rol (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rol_name VARCHAR(15) NOT NULL
    );

CREATE TABLE IF NOT EXISTS user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    id_rol INT,
    CONSTRAINT fk_user_rol FOREIGN KEY (id_rol) REFERENCES rol(id)
    );

CREATE TABLE IF NOT EXISTS server (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    ipv4 VARCHAR(15),
    ipv6 VARCHAR(39),
    mac VARCHAR(17) NOT NULL,
    status BOOLEAN DEFAULT FALSE NOT NULL,
    os VARCHAR(100),
    cpu VARCHAR(100),
    gpu VARCHAR(100),
    ram VARCHAR(50),
    storage VARCHAR(100),
    system_user VARCHAR(100),
    system_password VARCHAR(255),
    db_user VARCHAR(100),
    db_password VARCHAR(255)
    );

CREATE TABLE IF NOT EXISTS rol_server (
    id_rol INT NOT NULL,
    id_server INT NOT NULL,
    PRIMARY KEY (id_rol, id_server),
    CONSTRAINT fk_rs_rol FOREIGN KEY (id_rol) REFERENCES rol(id) ON DELETE CASCADE,
    CONSTRAINT fk_rs_server FOREIGN KEY (id_server) REFERENCES server(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS service (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    port INT NOT NULL,
    description VARCHAR(255),
    status BOOLEAN DEFAULT FALSE NOT NULL,
    id_server INT NOT NULL,
    CONSTRAINT fk_service_server FOREIGN KEY (id_server) REFERENCES server(id)
    );

-- USUARIO DEFAULT_______________________________________________________________
INSERT INTO rol (rol_name)
SELECT 'ADMIN' WHERE NOT EXISTS (SELECT 1 FROM rol WHERE rol_name = 'ADMIN');

INSERT INTO user (name, email, password_hash, id_rol)
SELECT 'admin', 'admin@admin.com', 'pbkdf2$120000$mEqJ0mJtdLbkrEmHcsgdQQ==$VqrW+nRHkRZgnM4w6LgKt/lfDTTPiCAzTg/yJC/hWfc=', (SELECT id FROM rol WHERE rol_name = 'ADMIN' LIMIT 1)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM user);