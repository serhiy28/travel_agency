import { SelectField } from '../SelectField'

export function CatalogFilters({
  filters,
  options,
  onFilterChange,
  onReset,
}) {
  return (
    <section className="toolbar" aria-label="Фільтри каталогу">
      <SelectField
        label="Тип туру"
        value={filters.tourType}
        onChange={(value) => onFilterChange({ ...filters, tourType: value })}
        options={options.tourTypes}
      />
      <SelectField
        label="Трансфер"
        value={filters.transferType}
        onChange={(value) => onFilterChange({ ...filters, transferType: value })}
        options={options.transferTypes}
      />
      <SelectField
        label="Готель"
        value={filters.hotelType}
        onChange={(value) => onFilterChange({ ...filters, hotelType: value })}
        options={options.hotelTypes}
      />
      <label className="field">
        <span>Макс. ціна</span>
        <input
          type="number"
          min="0"
          value={filters.maxPrice}
          onChange={(event) =>
            onFilterChange({ ...filters, maxPrice: event.target.value })
          }
          placeholder="Будь-яка"
        />
      </label>
      <button className="ghost-button toolbar-button" type="button" onClick={onReset}>
        Скинути
      </button>
    </section>
  )
}

