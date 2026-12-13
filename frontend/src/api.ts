export interface Student {
  id: number
  name: string
}

export interface Progress {
  completed: number
  total: number
  percent: number
}

export interface CourseSummary {
  id: number
  title: string
  enrolled: boolean
  /** null when the student is not enrolled */
  progress: Progress | null
}

export interface Lesson {
  id: number
  title: string
  position: number
  completed: boolean
}

export interface CourseDetail {
  id: number
  title: string
  lessons: Lesson[]
  progress: Progress
}

export interface CompletionResult {
  lessonId: number
  completed: boolean
  courseId: number
  progress: Progress
}

/** Throws an Error whose message is the server's ProblemDetail `detail`, ready to show as-is. */
async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, init)
  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try {
      const problem = await response.json()
      if (typeof problem.detail === 'string') message = problem.detail
    } catch {
      // body was not JSON; keep the generic message
    }
    throw new Error(message)
  }
  return response.json() as Promise<T>
}

export const api = {
  listStudents: () => request<Student[]>('/api/students'),
  listCourses: (studentId: number) => request<CourseSummary[]>(`/api/students/${studentId}/courses`),
  getCourse: (studentId: number, courseId: number) =>
    request<CourseDetail>(`/api/students/${studentId}/courses/${courseId}`),
  setCompletion: (studentId: number, lessonId: number, completed: boolean) =>
    request<CompletionResult>(`/api/students/${studentId}/lessons/${lessonId}/completion`, {
      method: completed ? 'PUT' : 'DELETE',
    }),
  enroll: (studentId: number, courseId: number) =>
    request<CourseSummary>(`/api/students/${studentId}/enrollments`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ courseId }),
    }),
}
