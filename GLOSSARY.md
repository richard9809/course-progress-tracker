# Course Progress Tracker

Lets Students enroll in Courses, mark Lessons complete, and see how far through each Course they are.

## Language

**Student**:
A person who takes Courses. Identified by a supplied ID; there is no sign-up or login.
_Avoid_: User, learner

**Course**:
A fixed, ordered set of Lessons that any Student may enroll in. All Courses are available to all Students.
_Avoid_: Class, module

**Lesson**:
One unit of a Course, with a position that fixes its display order. May be completed in any order.
_Avoid_: Chapter, step, item

**Enrollment**:
A Student's membership in a Course. At most one per Student per Course; it is permanent (no unenrolling).
_Avoid_: Registration, subscription

**Lesson Completion**:
The record that a Student has finished a Lesson. Exists only while the Lesson is complete; marking it incomplete removes it. At most one per Student per Lesson, and only for Lessons in an enrolled Course.
_Avoid_: Progress record, lesson status

**Progress**:
A Student's completed Lessons in a Course as a whole-number percentage of the Course's Lessons, rounded down. A Course with no Lessons has 0% Progress.
_Avoid_: Completion rate, score
