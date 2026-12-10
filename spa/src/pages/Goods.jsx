import { useState, useEffect, useCallback } from 'react'
import { goodsApi } from '../api'
import { useAuth } from '../auth/AuthContext'

const CATEGORIES = ['ALL', 'RAKIJA', 'JUICE', 'PRESERVE', 'DAIRY', 'MEAT', 'HONEY', 'FRUIT', 'VEGETABLE']

const SUBCATEGORIES = {
  RAKIJA: ['SLJIVOVICA', 'LOZOVACA', 'DUNJEVACA', 'KAJSIJEVACA', 'VILJAMOVKA', 'KLEKOVACA'],
  JUICE: ['APPLE_JUICE', 'PEAR_JUICE', 'RASPBERRY_JUICE', 'SOUR_CHERRY_JUICE'],
  PRESERVE: ['AJVAR', 'PINDJUR', 'LJUTENICA', 'SLATKO', 'PEKMEZ'],
  DAIRY: ['KAJMAK', 'PRLJO', 'ZLATIBORSKI_SIR'],
  MEAT: ['UZICKA_PRSUTA', 'SREMSKA_KOBASICA', 'DIMLJENO_MESO', 'SUDZUK'],
  HONEY: ['LIPOV_MED', 'BAGREMOV_MED', 'LIVADSKI_MED'],
  FRUIT: ['PLUMS', 'RASPBERRIES', 'QUINCE', 'APPLES', 'WALNUTS'],
  VEGETABLE: ['PEPPERS', 'TOMATOES', 'CUCUMBERS', 'POTATOES'],
}

const EMPTY_FORM = {
  name: '', description: '', subcategory: 'SLJIVOVICA', price: '', quantityAvailable: '1', weight: '', origin: '', harvestDate: ''
}

const PAGE_SIZE = 10

export default function Goods() {
  const { role } = useAuth()
  const [goods, setGoods] = useState([])
  const [filter, setFilter] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState(EMPTY_FORM)
  const [submitting, setSubmitting] = useState(false)
  const [sellId, setSellId] = useState(null)
  const [sellAmount, setSellAmount] = useState('')
  const [search, setSearch] = useState('')
  const [sort, setSort] = useState('createdAt')
  const [direction, setDirection] = useState('desc')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  const canManage = role === 'LANDOWNER' || role === 'ADMIN'

  const loadGoods = useCallback(() => {
    setLoading(true)
    goodsApi.getAll({ page, size: PAGE_SIZE, sort, direction, search: search || undefined })
      .then(data => {
        setGoods(data.content || [])
        setTotalPages(data.totalPages || 0)
        setTotalElements(data.totalElements || 0)
        setLoading(false)
      })
      .catch(e => { setError(e.message); setLoading(false) })
  }, [page, sort, direction, search])

  useEffect(() => { loadGoods() }, [loadGoods])

  useEffect(() => { setPage(0) }, [search, sort, direction])

  function handleSort(col) {
    if (sort === col) {
      setDirection(d => d === 'asc' ? 'desc' : 'asc')
    } else {
      setSort(col)
      setDirection('asc')
    }
  }

  function sortIcon(col) {
    if (sort !== col) return ' ↕'
    return direction === 'asc' ? ' ↑' : ' ↓'
  }

  async function handleCreate(e) {
    e.preventDefault()
    setSubmitting(true)
    try {
      await goodsApi.create({
        ...form,
        price: parseFloat(form.price),
        quantityAvailable: parseInt(form.quantityAvailable),
        weight: form.weight ? parseFloat(form.weight) : null,
        harvestDate: form.harvestDate || null,
      })
      setForm(EMPTY_FORM)
      setShowForm(false)
      loadGoods()
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  async function handleSell(id) {
    const amount = parseInt(sellAmount)
    if (!amount || amount <= 0) return
    try {
      await goodsApi.sell(id, amount)
      setSellId(null)
      setSellAmount('')
      loadGoods()
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleDelete(id) {
    if (!confirm('Delete this good?')) return
    try {
      await goodsApi.delete(id)
      loadGoods()
    } catch (err) {
      setError(err.message)
    }
  }

  function updateField(field, value) {
    setForm(prev => ({ ...prev, [field]: value }))
  }

  const filtered = filter === 'ALL' ? goods : goods.filter(g => g.category === filter)

  if (error) return <p className="center error">Error: {error}</p>

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1>Goods</h1>
        {canManage && !showForm && (
          <button className="btn-primary" onClick={() => setShowForm(true)}>+ New Good</button>
        )}
      </div>

      {showForm && (
        <form onSubmit={handleCreate} className="create-form">
          <h3>Create new good</h3>
          <div className="form-grid">
            <input placeholder="Name" required value={form.name}
              onChange={e => updateField('name', e.target.value)} />
            <input placeholder="Description" value={form.description}
              onChange={e => updateField('description', e.target.value)} />
            <select value={form.subcategory} onChange={e => updateField('subcategory', e.target.value)}>
              {Object.entries(SUBCATEGORIES).map(([cat, subs]) => (
                <optgroup key={cat} label={cat}>
                  {subs.map(s => <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>)}
                </optgroup>
              ))}
            </select>
            <input type="number" step="0.01" placeholder="Price (RSD)" required value={form.price}
              onChange={e => updateField('price', e.target.value)} />
            <input type="number" placeholder="Quantity" required value={form.quantityAvailable}
              onChange={e => updateField('quantityAvailable', e.target.value)} />
            <input type="number" step="0.01" placeholder="Weight (kg)" value={form.weight}
              onChange={e => updateField('weight', e.target.value)} />
            <input placeholder="Origin" value={form.origin}
              onChange={e => updateField('origin', e.target.value)} />
            <input type="date" placeholder="Harvest date" value={form.harvestDate}
              onChange={e => updateField('harvestDate', e.target.value)} />
          </div>
          <div className="form-actions">
            <button type="submit" className="btn-primary" disabled={submitting}>
              {submitting ? 'Creating...' : 'Create'}
            </button>
            <button type="button" className="btn-secondary" onClick={() => { setShowForm(false); setForm(EMPTY_FORM) }}>
              Cancel
            </button>
          </div>
        </form>
      )}

      <div className="search-bar">
        <input
          type="text"
          placeholder="Search goods by name..."
          value={search}
          onChange={e => setSearch(e.target.value)}
          className="search-input"
        />
      </div>

      <div className="filter-bar">
        {CATEGORIES.map(c => (
          <button key={c} className={`filter-btn ${filter === c ? 'active' : ''}`} onClick={() => setFilter(c)}>
            {c.charAt(0) + c.slice(1).toLowerCase()}
          </button>
        ))}
      </div>
      <p className="muted">
        Showing {filtered.length} of {totalElements} items
        {totalPages > 1 && ` · Page ${page + 1} of ${totalPages}`}
      </p>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th className="sortable" onClick={() => handleSort('name')}>Name{sortIcon('name')}</th>
              <th>Category</th>
              <th>Subcategory</th>
              <th className="sortable" onClick={() => handleSort('price')}>Price{sortIcon('price')}</th>
              <th className="sortable" onClick={() => handleSort('quantityAvailable')}>Qty{sortIcon('quantityAvailable')}</th>
              <th>Origin</th>
              {canManage && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={canManage ? 7 : 6} className="center">Loading...</td></tr>
            ) : filtered.length === 0 ? (
              <tr><td colSpan={canManage ? 7 : 6} className="center">No goods found</td></tr>
            ) : (
              filtered.map((g, i) => (
                <tr key={g.id || i}>
                  <td>{g.name}</td>
                  <td><span className="tag">{g.category}</span></td>
                  <td>{g.subcategory}</td>
                  <td className="num">{g.price?.toFixed(2)} RSD</td>
                  <td className="num">{g.quantityAvailable}</td>
                  <td>{g.origin || '—'}</td>
                  {canManage && (
                    <td style={{ display: 'flex', gap: '0.4rem', alignItems: 'center' }}>
                      {sellId === g.id ? (
                        <>
                          <input type="number" min="1" max={g.quantityAvailable} placeholder="Qty"
                            value={sellAmount} onChange={e => setSellAmount(e.target.value)}
                            style={{ width: '60px', padding: '0.2rem 0.4rem', fontSize: '0.8rem' }} />
                          <button className="btn-primary" style={{ padding: '0.2rem 0.5rem', fontSize: '0.78rem' }}
                            onClick={() => handleSell(g.id)}>Confirm</button>
                          <button className="btn-secondary" style={{ padding: '0.2rem 0.5rem', fontSize: '0.78rem' }}
                            onClick={() => { setSellId(null); setSellAmount('') }}>Cancel</button>
                        </>
                      ) : (
                        <>
                          <button className="btn-primary" style={{ padding: '0.2rem 0.5rem', fontSize: '0.78rem' }}
                            onClick={() => setSellId(g.id)} disabled={g.quantityAvailable === 0}>Put on Sale</button>
                          <button className="btn-danger-sm" onClick={() => handleDelete(g.id)}>Delete</button>
                        </>
                      )}
                    </td>
                  )}
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
      {totalPages > 1 && (
        <div className="pagination">
          <button className="btn-secondary" disabled={page === 0} onClick={() => setPage(p => p - 1)}>← Prev</button>
          <span className="muted">Page {page + 1} of {totalPages}</span>
          <button className="btn-secondary" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>Next →</button>
        </div>
      )}
    </div>
  )
}
