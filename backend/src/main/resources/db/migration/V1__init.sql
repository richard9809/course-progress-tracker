CREATE TABLE student (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE course (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE lesson (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    course_id BIGINT       NOT NULL,
    title     VARCHAR(200) NOT NULL,
    position  INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_lesson_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT uq_lesson_course_position UNIQUE (course_id, position)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE enrollment (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    student_id  BIGINT      NOT NULL,
    course_id   BIGINT      NOT NULL,
    enrolled_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (id),
    CONSTRAINT fk_enrollment_course  FOREIGN KEY (course_id)  REFERENCES course (id),
    CONSTRAINT uq_enrollment_student_course UNIQUE (student_id, course_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE lesson_completion (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    student_id   BIGINT      NOT NULL,
    lesson_id    BIGINT      NOT NULL,
    completed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_completion_student FOREIGN KEY (student_id) REFERENCES student (id),
    CONSTRAINT fk_completion_lesson  FOREIGN KEY (lesson_id)  REFERENCES lesson (id),
    CONSTRAINT uq_completion_student_lesson UNIQUE (student_id, lesson_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
