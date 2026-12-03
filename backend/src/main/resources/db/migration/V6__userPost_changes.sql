CREATE TYPE post_code_types AS ENUM(
    'angular',
    'cpp',
    'css',
    'go',
    'html',
    'java',
    'javascript',
    'jinja',
    'json',
    'less',
    'liquid',
    'markdown',
    'php',
    'python',
    'rust',
    'sass',
    'sql',
    'vue',
    'wast',
    'xml',
    'yaml'
);

ALTER TABLE users
    ADD COLUMN name VARCHAR(50) NOT NULL;

ALTER TABLE posts
    ALTER COLUMN code TYPE VARCHAR(3000),
    ADD COLUMN code_type post_code_types NOT NULL DEFAULT 'javascript';