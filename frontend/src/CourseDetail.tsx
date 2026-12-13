import type { CourseDetail as CourseDetailData } from './api'

interface Props {
  course: CourseDetailData
  onBack: () => void
}

export function CourseDetail({ course, onBack }: Props) {
  const { progress } = course
  return (
    <section>
      <button className="link" onClick={onBack}>
        ← All courses
      </button>
      <h2>{course.title}</h2>
      <div>
        <progress max={100} value={progress.percent} />{' '}
        <span>
          {progress.completed} of {progress.total} lessons · {progress.percent}%
        </span>
      </div>
      {course.lessons.length === 0 ? (
        <p className="muted">This course has no lessons yet.</p>
      ) : (
        <ol className="lesson-list">
          {course.lessons.map((lesson) => (
            <li key={lesson.id} className={lesson.completed ? 'done' : undefined}>
              <span aria-label={lesson.completed ? 'completed' : 'not completed'}>{lesson.completed ? '✓' : '○'}</span>{' '}
              {lesson.title}
            </li>
          ))}
        </ol>
      )}
    </section>
  )
}
