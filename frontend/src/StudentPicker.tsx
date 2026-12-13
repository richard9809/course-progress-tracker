import type { Student } from './api'

interface Props {
  students: Student[]
  selectedId: number
  onSelect: (id: number) => void
}

export function StudentPicker({ students, selectedId, onSelect }: Props) {
  return (
    <label>
      Student{' '}
      <select value={selectedId} onChange={(e) => onSelect(Number(e.target.value))}>
        {students.map((s) => (
          <option key={s.id} value={s.id}>
            {s.name}
          </option>
        ))}
      </select>
    </label>
  )
}
