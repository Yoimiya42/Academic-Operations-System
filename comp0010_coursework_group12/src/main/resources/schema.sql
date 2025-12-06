DROP TABLE IF EXISTS grade CASCADE;
DROP TABLE IF EXISTS registration CASCADE;
DROP TABLE IF EXISTS student CASCADE;
DROP TABLE IF EXISTS module CASCADE;
DROP TABLE IF EXISTS user_account CASCADE;

CREATE TABLE user_account(
    id SERIAL PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(255) Not Null,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE student(
  id INT PRIMARY KEY,
  first_name VARCHAR(30) NOT NULL,
  last_name VARCHAR(30) NOT NULL,
  username VARCHAR(30) NOT NULL UNIQUE,
  email VARCHAR(50) NOT NULL,
  user_id INT UNIQUE,
  FOREIGN KEY (user_id)
    REFERENCES user_account (id)
);

CREATE TABLE module(
  code VARCHAR(10) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
<<<<<<< HEAD
  mnc BOOLEAN NOT NULL

=======
  mnc BOOLEAN NOT NULL,
  teacher_username VARCHAR(10)
>>>>>>> 375d349a3b4b564a39e33a6fd229ce5f5d2b40d6
);

CREATE TABLE grade(
  id SERIAL PRIMARY KEY,
  score INT NOT NULL,
  student_id INT NOT NULL,
  module_code VARCHAR(10) NOT NULL,
  FOREIGN KEY (student_id)
    REFERENCES student (id),
  FOREIGN KEY (module_code)
    REFERENCES module (code),
  CONSTRAINT uq_student_grade_module UNIQUE (student_id, module_code)
);


CREATE TABLE registration(
  id SERIAL PRIMARY KEY,
  student_id INT NOT NULL,
  module_code VARCHAR(10) NOT NULL,
  registration_data DATE NOT NULL,
  status VARCHAR(50) NOT NULL,
  FOREIGN KEY (student_id)
    REFERENCES student (id),
  FOREIGN KEY (module_code)
    REFERENCES module (code),
  CONSTRAINT uq_student_module UNIQUE (student_id, module_code)
);