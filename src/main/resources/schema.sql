CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(32) NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(32) NOT NULL,
    student_no VARCHAR(32),
    role VARCHAR(16) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    credit_score INT NOT NULL DEFAULT 100,
    create_time DATETIME NULL,
    UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS reading_room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    floor_no INT NOT NULL,
    create_time DATETIME NULL
);

CREATE TABLE IF NOT EXISTS seat (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    seat_no VARCHAR(16) NOT NULL,
    seat_type VARCHAR(16) NOT NULL,
    has_power INT NOT NULL DEFAULT 0,
    status VARCHAR(16) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    reserve_date DATE NOT NULL,
    status VARCHAR(32) NOT NULL,
    check_in_deadline DATETIME NOT NULL,
    leave_time DATETIME NULL,
    create_time DATETIME NULL,
    update_time DATETIME NULL
);

CREATE TABLE IF NOT EXISTS reservation_slot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    slot_code VARCHAR(8) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservation_rule (
    id BIGINT PRIMARY KEY,
    max_hours_per_day INT NOT NULL,
    max_advance_days INT NOT NULL,
    check_in_early_min INT NOT NULL,
    check_in_window_min INT NOT NULL,
    temp_leave_limit_min INT NOT NULL,
    violation_penalty INT NOT NULL,
    min_credit_to_reserve INT NOT NULL
);

CREATE TABLE IF NOT EXISTS violation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    reservation_id BIGINT NOT NULL,
    violation_type VARCHAR(32) NOT NULL,
    credit_after INT NOT NULL,
    appealed INT NOT NULL DEFAULT 0,
    create_time DATETIME NULL
);

CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    notice_type VARCHAR(32) NOT NULL,
    content VARCHAR(300) NOT NULL,
    read_flag INT NOT NULL DEFAULT 0,
    create_time DATETIME NULL
);

CREATE TABLE IF NOT EXISTS announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(80) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    publisher_id BIGINT NOT NULL,
    create_time DATETIME NULL
);
