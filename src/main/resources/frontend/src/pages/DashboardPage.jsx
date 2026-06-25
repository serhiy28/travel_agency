import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getErrorMessage } from '../api/client'
import { useVouchers, useUsers } from '../api/hooks'
import { useAuth } from '../contexts/AuthContext'
import { formatEnum } from '../utils/formatters'
import { Feedback } from '../components/Feedback'
import { PageState } from '../components/PageState'
import { Alert } from '../components/Alert'
import {
  MyVouchersSection,
  CatalogVouchersSection,
  VouchersManagementSection,
  UsersManagementSection,
  BalanceSection,
} from '../components/Dashboard'

export function DashboardPage() {
  const { currentUser, loadCurrentUser } = useAuth()
  const vouchersApi = useVouchers()
  const usersApi = useUsers()
  const [ordered, setOrdered] = useState([])
  const [allVouchers, setAllVouchers] = useState([])
  const [allUsers, setAllUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [alertError, setAlertError] = useState(null)
  const [alertSuccess, setAlertSuccess] = useState(null)

  const isAdmin = currentUser.role === 'ADMIN'
  const canManage = currentUser.role === 'ADMIN' || currentUser.role === 'MANAGER'

  useEffect(() => {
    const loadDashboard = async () => {
      setLoading(true)
      setError('')

      try {
        const requests = [
          vouchersApi.getByUserId(currentUser.id),
          vouchersApi.getAll(),
        ]

        if (isAdmin) {
          requests.push(usersApi.getAll())
        }

        const [orderedData, vouchersData, usersData = []] = await Promise.all(requests)
        setOrdered(orderedData)
        setAllVouchers(vouchersData)
        setAllUsers(usersData)
      } catch (err) {
        setError(getErrorMessage(err))
      } finally {
        setLoading(false)
      }
    }

    loadDashboard()
  }, [currentUser.id, isAdmin])

  const runAction = async (action, successMessage, { refreshUser = false, successAlert = null } = {}) => {
    setMessage('')
    setError('')
    setAlertError(null)
    setAlertSuccess(null)

    try {
      await action()

      if (refreshUser) {
        await loadCurrentUser({ silent: true })
      }

      setLoading(true)
      try {
        const requests = [
          vouchersApi.getByUserId(currentUser.id),
          vouchersApi.getAll(),
        ]

        if (isAdmin) {
          requests.push(usersApi.getAll())
        }

        const [orderedData, vouchersData, usersData = []] = await Promise.all(requests)
        setOrdered(orderedData)
        setAllVouchers(vouchersData)
        setAllUsers(usersData)
      } catch (err) {
        setError(getErrorMessage(err))
      } finally {
        setLoading(false)
      }

      setMessage(successMessage)
      if (successAlert) {
        setAlertSuccess(successAlert)
      }
    } catch (err) {
      const errorMessage = getErrorMessage(err)

      // Показуємо Alert для помилки про недостаток коштів
      if (errorMessage.includes('Недостатньо')) {
        setAlertError({
          title: 'Недостатньо коштів',
          message: errorMessage,
        })
      } else {
        setError(errorMessage)
      }
    }
  }

  const orderVoucher = (voucher) =>
    runAction(
      () => vouchersApi.order(voucher.id),
      `Тур "${voucher.title}" додано до твоїх турів.`,
    )

  const deleteVoucher = (voucher) =>
    runAction(
      () => vouchersApi.delete(voucher.id),
      `Тур "${voucher.title}" видалено.`,
    )

  const toggleHot = (voucher) =>
    runAction(
      () => vouchersApi.changeHotStatus(voucher.id, !voucher.isHot),
      `Гарячий статус для "${voucher.title}" оновлено.`,
    )

  const changeVoucherStatus = (voucher, status) =>
    runAction(
      () => vouchersApi.changeStatus(voucher.id, status),
      `Статус туру "${voucher.title}" змінено.`,
    )

  const payVoucher = (voucher) =>
    runAction(
      () => vouchersApi.pay(voucher.id),
      `Тур "${voucher.title}" оплачено. Баланс оновлено.`,
      {
        refreshUser: true,
        successAlert: {
          title: 'Оплата успішна',
          message: `Тур "${voucher.title}" оплачено. З балансу списано $${Number(voucher.price).toFixed(2)}.`,
        },
      },
    )

  const cancelVoucher = (voucher) =>
    runAction(
      () => vouchersApi.cancel(voucher.id),
      `Замовлення туру "${voucher.title}" скасовано.`,
    )

  const toggleUser = (user) =>
    runAction(
      () => usersApi.changeStatus({ id: user.id, active: !user.active }),
      `Статус користувача ${user.username} оновлено.`,
    )

  const changeUserRole = (user, role) =>
    runAction(
      () => usersApi.changeRole(user.id, role),
      `Роль користувача ${user.username} змінено.`,
    )

   const topUpBalance = async (amount) => {
     setMessage('')
     setError('')

     try {
       const updatedUser = await usersApi.topUpBalance(amount)
       setMessage(`Баланс поповнено на ${amount}. Новий баланс: $${updatedUser.balance}`)

       // Оновимо currentUser в AuthContext
       await loadCurrentUser({ silent: true })

       // Перезавантажимо дані
       setLoading(true)
       try {
         const requests = [
           vouchersApi.getByUserId(currentUser.id),
           vouchersApi.getAll(),
         ]

         if (isAdmin) {
           requests.push(usersApi.getAll())
         }

         const [orderedData, vouchersData, usersData = []] = await Promise.all(requests)
         setOrdered(orderedData)
         setAllVouchers(vouchersData)
         setAllUsers(usersData)
       } catch (err) {
         setError(getErrorMessage(err))
       } finally {
         setLoading(false)
       }
     } catch (err) {
       setError(getErrorMessage(err))
     }
   }

  const alerts = (
    <>
      {alertError && (
        <Alert
          type="error"
          title={alertError.title}
          message={alertError.message}
          onClose={() => setAlertError(null)}
        />
      )}

      {alertSuccess && (
        <Alert
          type="success"
          title={alertSuccess.title}
          message={alertSuccess.message}
          onClose={() => setAlertSuccess(null)}
        />
      )}
    </>
  )

  if (loading) {
    return (
      <>
        <PageState title="Завантаження кабінету" />
        {alerts}
      </>
    )
  }

  return (
    <div className="dashboard">
      <section className="page-heading">
        <div>
          <p className="eyebrow">{formatEnum(currentUser.role)}</p>
          <h1>Кабінет</h1>
        </div>
        {isAdmin && (
          <Link className="primary-button" to="/admin/vouchers/new">
            Новий тур
          </Link>
        )}
      </section>

      <Feedback message={message} error={error} />

      {alerts}

      <BalanceSection
        balance={currentUser.balance} 
        onTopUp={topUpBalance}
        loading={loading}
      />

      <MyVouchersSection 
        ordered={ordered} 
        loading={loading}
        onPay={payVoucher}
        onCancel={cancelVoucher}
      />

      <section className="section-block">
        <div className="section-title">
          <h2>Каталог</h2>
          <span>{allVouchers.length}</span>
        </div>
        <CatalogVouchersSection
          vouchers={allVouchers}
          loading={loading}
          onOrder={orderVoucher}
          isAuthenticated={true}
        />
      </section>

      {canManage && (
        <VouchersManagementSection
          vouchers={allVouchers}
          loading={loading}
          isAdmin={isAdmin}
          onToggleHot={toggleHot}
          onTogglePaid={(voucher) => changeVoucherStatus(voucher, 'PAID')}
          onToggleCanceled={(voucher) => changeVoucherStatus(voucher, 'CANCELED')}
          onDelete={deleteVoucher}
        />
      )}

      {isAdmin && (
        <UsersManagementSection
          users={allUsers}
          loading={loading}
          onChangeRole={changeUserRole}
          onToggleStatus={toggleUser}
        />
      )}
    </div>
  )
}

