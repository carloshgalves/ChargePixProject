CREATE TABLE clientes (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          name VARCHAR(255) NOT NULL,
                          email VARCHAR(255),
                          telephone_number VARCHAR(255),
                          document_number VARCHAR(255) NOT NULL,
                          document_type VARCHAR(255) NOT NULL,
                          active BOOLEAN NOT NULL
);

CREATE TABLE cobrancas (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           value DECIMAL(10, 2) NOT NULL,
                           description VARCHAR(255),
                           due_date DATE,
                           payment_status VARCHAR(255),
                           client_id BIGINT NOT NULL,
                           active BOOLEAN NOT NULL,
                           qr_code_base64 TEXT,
                           pix_pay_load TEXT,

                           FOREIGN KEY (client_id) REFERENCES clientes(id)
);