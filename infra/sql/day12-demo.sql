USE orderdb;

CREATE TABLE IF NOT EXISTS demo_items (
    id    INT          NOT NULL AUTO_INCREMENT,
    name  VARCHAR(100) NOT NULL,
    price INT          NOT NULL,
    PRIMARY KEY (id)
);

INSERT INTO demo_items (name, price) VALUES ('연필', 500);
