CREATE DATABASE IF NOT EXISTS memberdb;
CREATE USER IF NOT EXISTS 'members'@'%' IDENTIFIED BY 'members1234';
GRANT ALL ON memberdb.* TO 'members'@'%';

CREATE TABLE IF NOT EXISTS memberdb.members LIKE shopdb.members;
INSERT IGNORE INTO memberdb.members SELECT * FROM shopdb.members;

ALTER TABLE memberdb.members MODIFY role VARCHAR(10);

SELECT COUNT(*) AS moved_members FROM memberdb.members;
