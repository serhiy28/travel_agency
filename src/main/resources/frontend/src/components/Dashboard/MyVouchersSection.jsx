import { VoucherGrid } from '../VoucherGrid'

export function MyVouchersSection({ ordered, loading, canOrder, onOrder, onPay, onCancel }) {
  if (loading) {
    return null
  }

  return (
    <section className="section-block">
      <div className="section-title">
        <h2>Мої тури</h2>
        <span>{ordered.length}</span>
      </div>
      <VoucherGrid
        vouchers={ordered}
        emptyText="У тебе ще немає замовлених турів."
        renderActions={(voucher) => (
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            {voucher.status === 'REGISTERED' && onPay && (
              <button
                className="primary-button"
                type="button"
                onClick={() => onPay(voucher)}
              >
                Оплатити
              </button>
            )}
            {voucher.status === 'REGISTERED' && onCancel && (
              <button
                className="ghost-button"
                type="button"
                onClick={() => onCancel(voucher)}
              >
                Скасувати
              </button>
            )}
            {canOrder && voucher.status !== 'PAID' && !onPay && (
              <button
                className="primary-button"
                type="button"
                onClick={() => onOrder(voucher)}
              >
                Замовити
              </button>
            )}
          </div>
        )}
      />
    </section>
  )
}

