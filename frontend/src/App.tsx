import { useEffect, useState } from 'react'
import { api, type CourseSummary, type Student } from './api'
import { CourseList } from './CourseList'
import { StudentPicker } from './StudentPicker'

export default function App() {
  const [students, setStudents] = useState<Student[]>([])
  const [studentId, setStudentId] = useState<number | null>(null)
  const [courses, setCourses] = useState<CourseSummary[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api
      .listStudents()
      .then((list) => {
        setStudents(list)
        // Held in component state only: a refresh resets to the first student.
        if (list.length > 0) setStudentId(list[0].id)
      })
      .catch((e: Error) => setError(e.message))
  }, [])

  useEffect(() => {
    if (studentId === null) return
    // Ignore a response that arrives after the student has changed again.
    let stale = false
    api
      .listCourses(studentId)
      .then((list) => {
        if (stale) return
        setCourses(list)
        setError(null)
      })
      .catch((e: Error) => {
        if (stale) return
        setCourses([])
        setError(e.message)
      })
    return () => {
      stale = true
    }
  }, [studentId])

  function selectStudent(id: number) {
    setCourses([])
    setError(null)
    setStudentId(id)
  }

  return (
    <main>
      <h1>Course Progress Tracker</h1>
      {error && (
        <div role="alert" className="banner">
          {error}
        </div>
      )}
      {studentId !== null && (
        <>
          <StudentPicker students={students} selectedId={studentId} onSelect={selectStudent} />
          <h2>Courses</h2>
          <CourseList courses={courses} />
        </>
      )}
    </main>
  )
}
