import type { CourseSummary } from './api'

interface Props {
  courses: CourseSummary[]
}

export function CourseList({ courses }: Props) {
  return (
    <ul className="course-list">
      {courses.map((course) => (
        <li key={course.id}>
          <h3>{course.title}</h3>
          {course.progress ? (
            <div>
              <progress max={100} value={course.progress.percent} />{' '}
              <span>
                {course.progress.completed} of {course.progress.total} lessons · {course.progress.percent}%
              </span>
            </div>
          ) : (
            <p className="muted">Not enrolled</p>
          )}
        </li>
      ))}
    </ul>
  )
}
