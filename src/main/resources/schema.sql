DROP TABLE IF EXISTS user_skills;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS job_tags;
DROP TABLE IF EXISTS jobs;

CREATE TABLE users (
                       name VARCHAR(255) PRIMARY KEY,
                       exp INT NOT NULL
);

CREATE TABLE user_skills (
                             user_name VARCHAR(255) REFERENCES users(name),
                             skill VARCHAR(255)
);

CREATE TABLE jobs (
                      title VARCHAR(255) PRIMARY KEY,
                      company VARCHAR(255) NOT NULL,
                      required_exp INT NOT NULL
);

CREATE TABLE job_tags (
                          job_title VARCHAR(255) REFERENCES jobs(title),
                          tag VARCHAR(255)
);