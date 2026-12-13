import type { CourseDetail as CourseDetailData } from './api'

interface Props {
  course: CourseDetailData
  /** true while a completion request is in flight; all checkboxes wait so progress updates arrive in order */
  saving: boolean
  onToggle: (lessonId: number, completed: boolean) => void
  onBack: () => void
}

export function CourseDetail({ course, saving, onToggle, onBack }: Props) {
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
              <label>
                {/* Controlled by server state: the box only changes once the server has confirmed. */}
                <input
                  type="checkbox"
                  checked={lesson.completed}
                  // aria-disabled, not disabled: a disabled input drops keyboard focus after every toggle.
                  aria-disabled={saving}
                  onChange={(e) => !saving && onToggle(lesson.id, e.target.checked)}
                />{' '}
                {lesson.title}
              </label>
            </li>
          ))}
        </ol>
      )}
    </section>
  )
}
