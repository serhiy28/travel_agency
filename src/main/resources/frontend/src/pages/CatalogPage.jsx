import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getErrorMessage } from '../api/client'
import { useVouchers, useMeta } from '../api/hooks'
import { useAuth } from '../contexts/AuthContext'
import { Feedback } from '../components/Feedback'
import { PageState } from '../components/PageState'
import { VoucherGrid } from '../components/VoucherGrid'
import { CatalogFilters, CatalogHero } from '../components/Catalog'

const initialFilters = {
  tourType: '',
  transferType: '',
  hotelType: '',
  maxPrice: '',
}

export function CatalogPage() {
  const navigate = useNavigate()
  const { currentUser } = useAuth()
  const vouchersApi = useVouchers()
  const metaApi = useMeta()

  const [filters, setFilters] = useState(initialFilters)
  const [options, setOptions] = useState({
    tourTypes: [],
    transferTypes: [],
    hotelTypes: [],
    voucherStatuses: [],
    roles: [],
  })
  const [catalogVouchers, setCatalogVouchers] = useState([])
  const [loading, setLoading] = useState(true)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    const loadCatalog = async () => {
      setLoading(true)
      setError('')

      try {
        const [optionsData, vouchersData] = await Promise.all([
          metaApi.getVoucherOptions(),
          vouchersApi.getAll(filters),
        ])

        setOptions(optionsData)
        setCatalogVouchers(vouchersData)
      } catch (err) {
        setError(getErrorMessage(err))
      } finally {
        setLoading(false)
      }
    }

    loadCatalog()
  }, [filters])

  const orderVoucher = async (voucher) => {
    if (!currentUser) {
      navigate('/login')
      return
    }

    setMessage('')
    setError('')

    try {
      await vouchersApi.order(voucher.id)
      setMessage(`Тур "${voucher.title}" додано до твого кабінету.`)
      // Перезавантажуємо каталог
      setLoading(true)
      try {
        const [optionsData, vouchersData] = await Promise.all([
          metaApi.getVoucherOptions(),
          vouchersApi.getAll(filters),
        ])
        setOptions(optionsData)
        setCatalogVouchers(vouchersData)
      } catch (err) {
        setError(getErrorMessage(err))
      } finally {
        setLoading(false)
      }
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  const resetFilters = () => {
    setFilters(initialFilters)
  }

  return (
    <>
      <CatalogHero />

      <CatalogFilters
        filters={filters}
        options={options}
        onFilterChange={setFilters}
        onReset={resetFilters}
      />

      <Feedback message={message} error={error} />

      {loading ? (
        <PageState title="Завантаження турів" />
      ) : (
        <VoucherGrid
          vouchers={catalogVouchers}
          emptyText="Турів за цими фільтрами немає."
          renderActions={(voucher) => (
            <button
              className="primary-button"
              type="button"
              onClick={() => orderVoucher(voucher)}
            >
              Замовити
            </button>
          )}
        />
      )}
    </>
  )
}

