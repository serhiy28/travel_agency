import { formatEnum, formatMoney, formatDate } from '../utils/formatters'

export function VoucherGrid({ vouchers, emptyText, renderActions }) {
  if (!vouchers.length) {
    return <p className="empty-state">{emptyText}</p>
  }

  return (
    <div className="voucher-grid">
      {vouchers.map((voucher) => (
        <article className="voucher-card" key={voucher.id}>
          <div className="voucher-card-header">
            <div>
              <p className="eyebrow">{formatEnum(voucher.tourType)}</p>
              <h3>{voucher.title}</h3>
            </div>
            {voucher.isHot && <span className="hot-badge">Hot</span>}
          </div>
          <p className="voucher-description">{voucher.description}</p>
          <dl className="voucher-meta">
            <div>
              <dt>Ціна</dt>
              <dd>{formatMoney(voucher.price)}</dd>
            </div>
            <div>
              <dt>Готель</dt>
              <dd>{formatEnum(voucher.hotelType)}</dd>
            </div>
            <div>
              <dt>Трансфер</dt>
              <dd>{formatEnum(voucher.transferType)}</dd>
            </div>
            <div>
              <dt>Статус</dt>
              <dd>{formatEnum(voucher.status)}</dd>
            </div>
            <div>
              <dt>Прибуття</dt>
              <dd>{formatDate(voucher.arrivalDate)}</dd>
            </div>
            <div>
              <dt>Виїзд</dt>
              <dd>{formatDate(voucher.evictionDate)}</dd>
            </div>
          </dl>
          {renderActions && <div className="card-actions">{renderActions(voucher)}</div>}
        </article>
      ))}
    </div>
  )
}

