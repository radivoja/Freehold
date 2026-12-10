import { useState, useEffect, useCallback } from 'react'
import { orderApi, goodsApi } from '../api'

const DEMO_CUSTOMER = '550e8400-e29b-41d4-a716-446655440000'
const PAGE_SIZE = 10

export default function Orders() {
  const [orders, setOrders] = useState([])
  const [goods, setGoods] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [form, setForm] = useState({ goodsId: '', quantity: 1, deliveryAddress: '' })
  const [search, setSearch] = useState('')
  const [sort, setSort] = useState('createdAt')
  const [direction, setDirection] = useState('desc')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  const loadOrders = useCallback(() => {
    setLoading(true)
    orderApi.getAll({ page, size: PAGE_SIZE, sort, direction, search: search || undefined })
      .then(data => {
        setOrders(data.content || [])
        setTotalPages(data.totalPages || 0)
        setTotalElements(data.totalElements || 0)
        setLoading(false)
      })
      .catch(e => { setError(e.message); setLoading(false) })
  }, [page, sort, direction, search])

  useEffect(() => {
    goodsApi.getAll({ size: 100 })
      .then(data => setGoods(data.content || []))
      .catch(() => {})
  }, [])

  useEffect(() => { loadOrders() }, [loadOrders])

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

  const handleSubmit = async (e) => {
    e.preventDefault()
    const selected = goods.find(g => g.id === form.goodsId)
    if (!selected) return
    setSubmitting(true)
    try {
      await orderApi.create({
        customerId: DEMO_CUSTOMER,
        goodsId: selected.id,
        goodsName: selected.name,
        quantity: parseInt(form.quantity),
        totalPrice: selected.price * parseInt(form.quantity),
        deliveryAddress: form.deliveryAddress,
      })
      setForm({ goodsId: '', quantity: 1, deliveryAddress: '' })
      loadOrders()
    } catch (err) {
      setError(err.message)
    }
    setSubmitting(false)
  }

  return (
    <div>
      <h1>Orders</h1>

      <div className="card form-card">
        <h2>Place an order</h2>
        {error && <p className="error">{error}</p>}
        <form onSubmit={handleSubmit}>
          <label>
            Product
            <select value={form.goodsId} onChange={e => setForm({ ...form, goodsId: e.target.value })} required>
              <option value="">Select a product...</option>
              {goods.map(g => (
                <option key={g.id} value={g.id}>{g.name} — {g.price?.toFixed(2)} RSD</option>
              ))}
            </select>
          </label>
          <label>
            Quantity
            <input type="number" min="1" max="999" value={form.quantity}
              onChange={e => setForm({ ...form, quantity: e.target.value })} required />
          </label>
          <label>
            Delivery address
            <input type="text" value={form.deliveryAddress} placeholder="Belgrade, Serbia"
              onChange={e => setForm({ ...form, deliveryAddress: e.target.value })} required />
          </label>
          <button type="submit" disabled={submitting}>{submitting ? 'Placing...' : 'Place order'}</button>
        </form>
      </div>

      <h2>Order history</h2>

      <div className="search-bar">
        <input
          type="text"
          placeholder="Search orders by product name..."
          value={search}
          onChange={e => setSearch(e.target.value)}
          className="search-input"
        />
      </div>

      {totalElements === 0 && !loading ? (
        <p className="muted">No orders yet</p>
      ) : (
        <>
          <p className="muted">
            Showing {orders.length} of {totalElements} orders
            {totalPages > 1 && ` · Page ${page + 1} of ${totalPages}`}
          </p>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th className="sortable" onClick={() => handleSort('goodsName')}>Product{sortIcon('goodsName')}</th>
                  <th className="sortable" onClick={() => handleSort('quantity')}>Qty{sortIcon('quantity')}</th>
                  <th className="sortable" onClick={() => handleSort('totalPrice')}>Total{sortIcon('totalPrice')}</th>
                  <th className="sortable" onClick={() => handleSort('status')}>Status{sortIcon('status')}</th>
                  <th>Address</th>
                  <th className="sortable" onClick={() => handleSort('createdAt')}>Created{sortIcon('createdAt')}</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan={6} className="center">Loading...</td></tr>
                ) : orders.length === 0 ? (
                  <tr><td colSpan={6} className="center">No orders found</td></tr>
                ) : (
                  orders.map(o => (
                    <tr key={o.id}>
                      <td>{o.goodsName}</td>
                      <td className="num">{o.quantity}</td>
                      <td className="num">{o.totalPrice?.toFixed(2)} RSD</td>
                      <td><span className={`status status-${o.status?.toLowerCase()}`}>{o.status}</span></td>
                      <td>{o.deliveryAddress}</td>
                      <td className="muted">{new Date(o.createdAt).toLocaleString()}</td>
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
        </>
      )}
    </div>
  )
}
