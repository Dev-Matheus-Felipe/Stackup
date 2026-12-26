ALTER TABLE posts
    DROP CONSTRAINT IF EXISTS posts_user_id_fkey,
    ADD COLUMN created_at DATE DEFAULT CURRENT_DATE,
    ADD COLUMN code VARCHAR(1000),

    ADD CONSTRAINT posts_user_id_fkey
        FOREIGN KEY (user_id) 
        REFERENCES users(id)
        ON DELETE CASCADE;

ALTER TABLE posts RENAME COLUMN description to body;

-------------------------------------------------------- 

ALTER TABLE comments
    DROP CONSTRAINT IF EXISTS comments_post_id_fkey,
    ADD COLUMN created_at DATE DEFAULT CURRENT_DATE,

    ADD COLUMN author BIGINT 
        REFERENCES users(id) 
        ON DELETE CASCADE NOT NULL,
        
    ADD CONSTRAINT comments_post_id_fkey 
        FOREIGN KEY (post_id) 
        REFERENCES posts(id) 
        ON DELETE CASCADE;

ALTER TABLE comments RENAME COLUMN text TO body;

-------------------------------------------------------- 

ALTER TABLE users
    ADD COLUMN created_at DATE DEFAULT CURRENT_DATE,
    ADD COLUMN portfolio_url VARCHAR(300),
    ADD COLUMN bio VARCHAR(500),

    ADD COLUMN avatar VARCHAR(500) NOT NULL
        DEFAULT floor(random() * 6)::int::text,

    ADD CONSTRAINT users_portfolio_url
        CHECK (portfolio_url ~ '^https://');

-------------------------------------------------------- 

CREATE TABLE tags(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(100) NOT NULL,
    css_color VARCHAR(50) NOT NULL,
    css_bg VARCHAR(50) NOT NULL
);

CREATE TABLE posts_tags(
    post_id BIGINT REFERENCES posts(id) ON DELETE CASCADE NOT NULL,
    tag_id BIGINT REFERENCES tags(id) ON DELETE CASCADE NOT NULL,

    PRIMARY KEY (post_id, tag_id)
);

-------------------------------------------------------- 

CREATE TABLE post_favorites(
    post_id BIGINT REFERENCES posts(id) ON DELETE CASCADE NOT NULL,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE NOT NULL,

    PRIMARY KEY(post_id, user_id)
);

