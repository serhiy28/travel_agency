import { VoucherGrid } from '../VoucherGrid'

export function CatalogVouchersSection({ vouchers, emptyText = 'Турів за цими фільтрами немає.', loading, onOrder, isAuthenticated, onNavigateToLogin }) {
  if (loading) {
    return null
  }

  return (
    <VoucherGrid
      vouchers={vouchers}
      emptyText={emptyText}
      renderActions={(voucher) => (
        <button
          className="primary-button"
          type="button"
          onClick={() => {
            if (!isAuthenticated) {
              onNavigateToLogin()
            } else {
              onOrder(voucher)
            }
          }}
        >
          Замовити
        </button>
      )}
    />
  )
}

