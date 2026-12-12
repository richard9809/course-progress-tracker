INSERT INTO student (id, name) VALUES
    (1, 'Alice'),
    (2, 'Bob'),
    (3, 'Carol');

INSERT INTO course (id, title) VALUES
    (1, 'Intro to Java'),
    (2, 'Spring Boot Basics'),
    (3, 'Coming Soon: Advanced Topics');

INSERT INTO lesson (id, course_id, title, position) VALUES
    (1, 1, 'Variables and Types', 1),
    (2, 1, 'Control Flow', 2),
    (3, 1, 'Classes and Objects', 3),
    (4, 1, 'Collections', 4),
    (5, 2, 'Project Setup', 1),
    (6, 2, 'Controllers', 2),
    (7, 2, 'Persistence with JPA', 3),
    (8, 2, 'Validation and Errors', 4),
    (9, 2, 'Testing', 5);
-- Course 3 intentionally has no lessons (exercises the 0% case).
