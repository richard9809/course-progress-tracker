import type { CourseSummary } from './api'

interface Props {
  courses: CourseSummary[]
  /** id of the course being enrolled in, if a request is in flight */
  enrollingId: number | null
  onEnroll: (courseId: number) => void
  onOpen: (courseId: number) => void
}

export function CourseList({ courses, enrollingId, onEnroll, onOpen }: Props) {
  return (
    <ul className="course-list">
      {courses.map((course) => (
        <li key={course.id}>
          <h3>
            {course.progress ? (
              <button className="link" onClick={() => onOpen(course.id)}>
                {course.title}
              </button>
            ) : (
              course.title
            )}
          </h3>
          {course.progress ? (
            <div>
              <progress max={100} value={course.progress.percent} />{' '}
              <span>
                {course.progress.completed} of {course.progress.total} lessons · {course.progress.percent}%
              </span>
            </div>
          ) : (
            <p className="muted">
              Not enrolled{' '}
              <button disabled={enrollingId !== null} onClick={() => onEnroll(course.id)}>
                {enrollingId === course.id ? 'Enrolling…' : 'Enroll'}
              </button>
            </p>
          )}
        </li>
      ))}
    </ul>
  )
}
