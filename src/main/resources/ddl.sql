CREATE TABLE products
(
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,

    name     VARCHAR(255) NOT NULL,

    materials DOUBLE,
    extra_materials DOUBLE,
    waste DOUBLE,

    salary_main DOUBLE,
    salary_extra DOUBLE,

    preparing_cost DOUBLE,
    overhead DOUBLE,

    quantity INT
);