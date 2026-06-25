import { useState } from 'react'
import { TextField } from '../TextField'

export function BalanceSection({ balance, onTopUp, loading }) {
  const [amount, setAmount] = useState('')
  const [showForm, setShowForm] = useState(false)

  const handleTopUp = async () => {
    if (!amount || parseFloat(amount) <= 0) {
      return
    }
    await onTopUp(parseFloat(amount))
    setAmount('')
    setShowForm(false)
  }

  return (
    <section className="section-block">
      <div className="section-title">
        <h2>Баланс</h2>
      </div>

      <div className="balance-info">
        <div className="balance-display">
          <p className="balance-label">Ваш баланс</p>
          <p className="balance-amount">${(balance || 0).toFixed(2)}</p>
        </div>

        {!showForm ? (
          <button
            className="primary-button"
            type="button"
            onClick={() => setShowForm(true)}
            disabled={loading}
          >
            Поповнити баланс
          </button>
        ) : (
          <div className="balance-form">
            <TextField
              label="Сума для поповнення"
              type="number"
              min="0"
              step="0.01"
              value={amount}
              onChange={(value) => setAmount(value)}
              placeholder="0.00"
              disabled={loading}
            />
            <div className="form-actions">
              <button
                className="primary-button"
                type="button"
                onClick={handleTopUp}
                disabled={loading || !amount || parseFloat(amount) <= 0}
              >
                {loading ? 'Обробка...' : 'Поповнити'}
              </button>
              <button
                className="ghost-button"
                type="button"
                onClick={() => {
                  setShowForm(false)
                  setAmount('')
                }}
                disabled={loading}
              >
                Скасувати
              </button>
            </div>
          </div>
        )}
      </div>
    </section>
  )
}

