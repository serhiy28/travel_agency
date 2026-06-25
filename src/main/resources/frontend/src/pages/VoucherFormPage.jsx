import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getErrorMessage } from '../api/client'
import { useVouchers, useMeta } from '../api/hooks'
import { emptyVoucherForm } from '../utils/constants'
import { Feedback } from '../components/Feedback'
import { PageState } from '../components/PageState'
import { VoucherFormFields } from '../components/Voucher'

export function VoucherFormPage() {
  const navigate = useNavigate()
  const { voucherId } = useParams()
  const isEdit = Boolean(voucherId)
  const { getById, create, update } = useVouchers()
  const { getVoucherOptions } = useMeta()

  const [options, setOptions] = useState({
    tourTypes: [],
    transferTypes: [],
    hotelTypes: [],
    voucherStatuses: [],
  })
  const [form, setForm] = useState(emptyVoucherForm)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function loadForm() {
      setLoading(true)
      setError('')

      try {
        const optionsData = await getVoucherOptions()
        const voucherData = isEdit ? await getById(voucherId) : null

        if (!active) {
          return
        }

        setOptions(optionsData)
        setForm({
          ...emptyVoucherForm,
          tourType: optionsData.tourTypes[0] || '',
          transferType: optionsData.transferTypes[0] || '',
          hotelType: optionsData.hotelTypes[0] || '',
          ...(voucherData || {}),
          price: voucherData?.price ?? '',
          isHot: Boolean(voucherData?.isHot),
        })
      } catch (err) {
        if (active) {
          setError(getErrorMessage(err))
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadForm()

    return () => {
      active = false
    }
  }, [isEdit, voucherId, getById, getVoucherOptions])

  const updateField = (name, value) => {
    setForm((current) => ({ ...current, [name]: value }))
  }

  const submit = async (event) => {
    event.preventDefault()
    setSaving(true)
    setError('')

    const payload = {
      ...form,
      price: Number(form.price),
      isHot: Boolean(form.isHot),
    }

    try {
      if (isEdit) {
        await update(voucherId, payload)
      } else {
        await create(payload)
      }

      navigate('/dashboard')
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <PageState title="Завантаження форми" />
  }

  return (
    <section className="form-page">
      <div className="page-heading">
        <div>
          <p className="eyebrow">Admin</p>
          <h1>{isEdit ? 'Редагування туру' : 'Новий тур'}</h1>
        </div>
      </div>

      <VoucherFormFields
        form={form}
        options={options}
        error={error}
        onFieldChange={updateField}
        onSubmit={submit}
        onCancel={() => navigate('/dashboard')}
        loading={saving}
        isEdit={isEdit}
      />
    </section>
  )
}

