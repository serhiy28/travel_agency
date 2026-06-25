import { formatEnum } from '../utils/formatters'

export function SelectField({ label, value, onChange, options, required }) {
  return (
    <label className="field">
      <span>{label}</span>
      <select
        value={value}
        onChange={(event) => onChange(event.target.value)}
        required={required}
      >
        {!required && <option value="">Усі</option>}
        {options.map((option) => (
          <option key={option} value={option}>
            {formatEnum(option)}
          </option>
        ))}
      </select>
    </label>
  )
}

