CREATE TABLE IF NOT EXISTS categories (
    id int primary key auto_increment,
    name varchar(200) not null,
    created_at timestamp default current_timestamp,
    create_id varchar(200),
    updated_at timestamp default current_timestamp on update current_timestamp,
    updated_id varchar(200)
);

CREATE TABLE IF NOT EXISTS brands (
    id int primary key auto_increment,
    name varchar(200) not null,
    origin enum('DOMESTIC', 'OVERSEAS') not null,
    created_at timestamp default current_timestamp,
    create_id varchar(200),
    updated_at timestamp default current_timestamp on update current_timestamp,
    updated_id varchar(200)
);

CREATE TABLE IF NOT EXISTS users (
    id int primary key auto_increment,
    name varchar(200) not null,
    birthday date ,
    gender enum('MALE', 'FEMALE') ,
    created_at timestamp default current_timestamp,
    create_id varchar(200),
    updated_at timestamp default current_timestamp on update current_timestamp,
    updated_id varchar(200)
);

CREATE TABLE IF NOT EXISTS goods(
    id int primary key auto_increment,
    name varchar(200) not null,
    season enum('SS', 'FW', 'ALL', 'NO', 'HS') not null,
    gender enum('MEN', 'WOMEN', 'UNISEX') not null,
    style enum('SPORT', 'LUXURY', 'CASUAL', 'MINIMAL', 'FORMAL', 'STREET') not null,
    base_price decimal(10, 2) not null,
    material varchar(50),
    brand_id int not null,
    category_id int not null,
    created_at timestamp default current_timestamp,
    create_id varchar(200),
    updated_at timestamp default current_timestamp on update current_timestamp,
    updated_id varchar(200),
    FOREIGN KEY (brand_id) REFERENCES brands(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS goods_detail(
    id int primary key auto_increment,
    goods_id int not null,
    color enum('BLACK', 'WHITE', 'NAVY', 'GRAY', 'RED', 'BLUE', 'GREEN', 'YELLOW', 'BROWN', 'PINK') not null,
    size enum('XS', 'S', 'M', 'L', 'XL', 'XXL') not null,
    stock int not null default 0,
    created_at timestamp default current_timestamp,
    create_id varchar(200),
    updated_at timestamp default current_timestamp on update current_timestamp,
    updated_id varchar(200),
    FOREIGN KEY (goods_id) REFERENCES goods(id)
);

CREATE TABLE IF NOT EXISTS orders (
    id int primary key auto_increment,
    user_id int not null,
    total_amount decimal(10, 2) not null,
    status enum('PENDING','COMPLETED','CANCELLED') not null default 'PENDING',
    order_date DATETIME not null,
    created_at timestamp default current_timestamp,
    create_id varchar(200),
    updated_at timestamp default current_timestamp on update current_timestamp,
    updated_id varchar(200),
    FOREIGN KEY (user_id) REFERENCES users(id)
);


CREATE TABLE IF NOT EXISTS order_detail (
    id int primary key auto_increment,
    order_id int not null,
    goods_detail_id int not null,
    quantity int not null,
    price decimal(10, 2) not null,
    created_at timestamp default current_timestamp,
    create_id varchar(200),
    updated_at timestamp default current_timestamp on update current_timestamp,
    updated_id varchar(200),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (goods_detail_id) REFERENCES goods_detail(id)
);