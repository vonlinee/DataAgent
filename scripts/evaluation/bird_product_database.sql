CREATE SCHEMA IF NOT EXISTS product_db;
CREATE TABLE IF NOT EXISTS product_db.products (id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, price DECIMAL(10,2) NOT NULL, stock INT NOT NULL);
CREATE TABLE IF NOT EXISTS product_db.categories (id INT PRIMARY KEY, name VARCHAR(50) NOT NULL);
CREATE TABLE IF NOT EXISTS product_db.product_categories (product_id INT NOT NULL, category_id INT NOT NULL, PRIMARY KEY(product_id, category_id));
MERGE INTO product_db.products KEY(id) VALUES (1,'智能手机',2999.00,100),(2,'T恤衫',89.00,500),(3,'小说',39.00,200),(4,'咖啡机',599.00,50),(5,'牛奶',15.00,300),(6,'笔记本电脑',4999.00,30),(7,'沙发',2599.00,10),(8,'巧克力',25.00,100),(9,'羽绒服',399.00,80),(10,'历史书',69.00,150);
MERGE INTO product_db.categories KEY(id) VALUES (1,'电子产品'),(2,'服装'),(3,'图书'),(4,'家居用品'),(5,'食品');
MERGE INTO product_db.product_categories KEY(product_id,category_id) VALUES (1,1),(2,2),(3,3),(4,1),(4,4),(5,5),(6,1),(7,4),(8,5),(9,2),(10,3);
