import { TextField } from '../TextField'
import { SelectField } from '../SelectField'
import { Feedback } from '../Feedback'

export function VoucherFormFields({
  form,
  options,
  error,
  onFieldChange,
  onSubmit,
  onCancel,
  loading,
  isEdit,
}) {
  return (
    <form className="voucher-form" onSubmit={onSubmit}>
      <TextField
        label="Назва"
        value={form.title}
        onChange={(value) => onFieldChange('title', value)}
        required
      />
      <label className="field field-wide">
        <span>Опис</span>
        <textarea
          value={form.description}
          onChange={(event) => onFieldChange('description', event.target.value)}
          rows="5"
          required
        />
      </label>
      <TextField
        label="Ціна"
        type="number"
        min="1"
        value={form.price}
        onChange={(value) => onFieldChange('price', value)}
        required
      />
      <SelectField
        label="Тип туру"
        value={form.tourType}
        onChange={(value) => onFieldChange('tourType', value)}
        options={options.tourTypes || []}
        required
      />
      <SelectField
        label="Трансфер"
        value={form.transferType}
        onChange={(value) => onFieldChange('transferType', value)}
        options={options.transferTypes || []}
        required
      />
      <SelectField
        label="Готель"
        value={form.hotelType}
        onChange={(value) => onFieldChange('hotelType', value)}
        options={options.hotelTypes || []}
        required
      />
      <SelectField
        label="Статус"
        value={form.status}
        onChange={(value) => onFieldChange('status', value)}
        options={options.voucherStatuses || []}
        required
      />
      <TextField
        label="Дата прибуття"
        type="date"
        value={form.arrivalDate}
        onChange={(value) => onFieldChange('arrivalDate', value)}
        required
      />
      <TextField
        label="Дата виїзду"
        type="date"
        value={form.evictionDate}
        onChange={(value) => onFieldChange('evictionDate', value)}
        required
      />
      <label className="check-field">
        <input
          type="checkbox"
          checked={form.isHot}
          onChange={(event) => onFieldChange('isHot', event.target.checked)}
        />
        <span>Гарячий тур</span>
      </label>
      <Feedback error={error} />
      <div className="form-actions">
        <button className="primary-button" type="submit" disabled={loading}>
          {loading ? 'Збереження...' : 'Зберегти'}
        </button>
        <button className="ghost-button" type="button" onClick={onCancel}>
          Скасувати
        </button>
      </div>
    </form>
  )
}

