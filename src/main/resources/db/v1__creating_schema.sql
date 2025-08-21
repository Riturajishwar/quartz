CREATE TABLE QuartzJob (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    expression VARCHAR(255),
    description VARCHAR(255),
    apiConfig TEXT
);
