import { Link } from 'react-router-dom'
import { formatEnum } from '../../utils/formatters'

export function VouchersManagementSection({
  vouchers,
  loading,
  isAdmin,
  onToggleHot,
  onTogglePaid,
  onToggleCanceled,
  onDelete,
}) {
  if (loading || !vouchers.length) {
    return null
  }

  return (
    <section className="section-block">
      <div className="section-title">
        <h2>Керування турами</h2>
        <span>{vouchers.length}</span>
      </div>
      <div className="management-list">
        {vouchers.map((voucher) => (
          <div className="management-row" key={voucher.id}>
            <div>
              <strong>{voucher.title}</strong>
              <span>
                {formatEnum(voucher.status)} / {voucher.isHot ? 'Hot' : 'Regular'}
              </span>
            </div>
            <div className="row-actions">
              <button
                className="ghost-button"
                type="button"
                onClick={() => onToggleHot(voucher)}
              >
                {voucher.isHot ? 'Зняти hot' : 'Зробити hot'}
              </button>
              <button
                className="ghost-button"
                type="button"
                onClick={() => onTogglePaid(voucher)}
                disabled={voucher.status !== 'REGISTERED'}
              >
                Paid
              </button>
              <button
                className="ghost-button"
                type="button"
                onClick={() => onToggleCanceled(voucher)}
                disabled={voucher.status !== 'REGISTERED'}
              >
                Canceled
              </button>
              {isAdmin && (
                <>
                  <Link className="ghost-button" to={`/admin/vouchers/${voucher.id}/edit`}>
                    Редагувати
                  </Link>
                  <button
                    className="danger-button"
                    type="button"
                    onClick={() => onDelete(voucher)}
                  >
                    Видалити
                  </button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </section>
  )
}

