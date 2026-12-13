import { useEffect, useRef, useState } from 'react'
import { api, type CourseSummary, type Student } from './api'
import { CourseList } from './CourseList'
import { StudentPicker } from './StudentPicker'

export default function App() {
  const [students, setStudents] = useState<Student[]>([])
  const [studentId, setStudentId] = useState<number | null>(null)
  const [courses, setCourses] = useState<CourseSummary[]>([])
  const [error, setError] = useState<string | null>(null)
  const [enrollingId, setEnrollingId] = useState<number | null>(null)
  // Latest selected student, readable from async callbacks that must ignore a stale student.
  const studentIdRef = useRef<number | null>(null)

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
    studentIdRef.current = studentId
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
    studentIdRef.current = id // synchronously, so in-flight responses for the old student see the change
    setCourses([])
    setError(null)
    setEnrollingId(null)
    setStudentId(id)
  }

  function enroll(courseId: number) {
    if (studentId === null) return
    const forStudent = studentId
    setError(null)
    setEnrollingId(courseId)
    api
      .enroll(forStudent, courseId)
      .then((updated) => {
        // The student may have been switched while the request was in flight; only apply it to their own list.
        if (forStudent !== studentIdRef.current) return
        setCourses((list) => list.map((c) => (c.id === updated.id ? updated : c)))
      })
      .catch((e: Error) => {
        if (forStudent !== studentIdRef.current) return
        setError(e.message)
        // Re-sync with the server so the list never contradicts the message (e.g. "already enrolled").
        api
          .listCourses(forStudent)
          .then((list) => {
            if (forStudent === studentIdRef.current) setCourses(list)
          })
          .catch(() => {})
      })
      .finally(() => {
        if (forStudent === studentIdRef.current) setEnrollingId(null)
      })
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
          <CourseList courses={courses} enrollingId={enrollingId} onEnroll={enroll} />
        </>
      )}
    </main>
  )
}
