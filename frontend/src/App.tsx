import { useEffect, useRef, useState } from 'react'
import { api, type CourseDetail as CourseDetailData, type CourseSummary, type Student } from './api'
import { CourseDetail } from './CourseDetail'
import { CourseList } from './CourseList'
import { StudentPicker } from './StudentPicker'

export default function App() {
  const [students, setStudents] = useState<Student[]>([])
  const [studentId, setStudentId] = useState<number | null>(null)
  const [courses, setCourses] = useState<CourseSummary[]>([])
  const [error, setError] = useState<string | null>(null)
  const [enrollingId, setEnrollingId] = useState<number | null>(null)
  const [openCourse, setOpenCourse] = useState<CourseDetailData | null>(null)
  const [saving, setSaving] = useState(false)
  // Latest selected student, readable from async callbacks that must ignore a stale student.
  const studentIdRef = useRef<number | null>(null)
  // Bumped whenever the detail view is opened, closed or the student changes; a response applies only if it still matches.
  const detailRequestRef = useRef(0)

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
    detailRequestRef.current++
    setCourses([])
    setError(null)
    setEnrollingId(null)
    setOpenCourse(null)
    setSaving(false)
    setStudentId(id)
  }

  function reloadCourses(forStudent: number) {
    api
      .listCourses(forStudent)
      .then((list) => {
        if (forStudent === studentIdRef.current) setCourses(list)
      })
      .catch(() => {})
  }

  function openCourseDetail(courseId: number) {
    if (studentId === null) return
    const forStudent = studentId
    const request = ++detailRequestRef.current
    const current = () => request === detailRequestRef.current && forStudent === studentIdRef.current
    setError(null)
    api
      .getCourse(forStudent, courseId)
      .then((detail) => {
        if (current()) setOpenCourse(detail)
      })
      .catch((e: Error) => {
        if (!current()) return
        setError(e.message)
        reloadCourses(forStudent) // keep the list consistent with the message (e.g. "not enrolled")
      })
  }

  function toggleLesson(lessonId: number, completed: boolean) {
    if (studentId === null || saving) return
    const forStudent = studentId
    const request = detailRequestRef.current
    const current = () => request === detailRequestRef.current && forStudent === studentIdRef.current
    setError(null)
    setSaving(true)
    api
      .setCompletion(forStudent, lessonId, completed)
      .then((result) => {
        if (!current()) return
        // Progress comes from the response, not from local arithmetic.
        setOpenCourse((course) =>
          course && course.id === result.courseId
            ? {
                ...course,
                progress: result.progress,
                lessons: course.lessons.map((l) => (l.id === result.lessonId ? { ...l, completed: result.completed } : l)),
              }
            : course,
        )
      })
      .catch((e: Error) => {
        // Nothing was changed locally, so the checkbox keeps its previous state; just explain why.
        if (current()) setError(e.message)
      })
      .finally(() => {
        if (current()) setSaving(false)
      })
  }

  function closeCourse() {
    detailRequestRef.current++ // drop any detail response still in flight
    setError(null)
    setSaving(false)
    setOpenCourse(null)
    if (studentId !== null) reloadCourses(studentId)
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
        reloadCourses(forStudent)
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
          {openCourse ? (
            <CourseDetail course={openCourse} saving={saving} onToggle={toggleLesson} onBack={closeCourse} />
          ) : (
            <>
              <h2>Courses</h2>
              <CourseList courses={courses} enrollingId={enrollingId} onEnroll={enroll} onOpen={openCourseDetail} />
            </>
          )}
        </>
      )}
    </main>
  )
}
