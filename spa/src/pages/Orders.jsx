import { useState, useEffect, useCallback } from 'react'
import { orderApi } from '../api'
import { useAuth } from '../auth/AuthContext'

const PAGE_SIZE = 10

export default function Orders() {
  const { user } = useAuth()
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [sort, setSort] = useState('createdAt')
  const [direction, setDirection] = useState('desc')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [cancelling, setCancelling] = useState(null)

  const loadOrders = useCallback(() => {
    setLoading(true)
    orderApi.getAll({ page, size: PAGE_SIZE, sort, direction })
      .then(data => {
        setOrders(data.content || [])
        setTotalPages(data.totalPages || 0)
        setTotalElements(data.totalElements || 0)
        setLoading(false)
      })
      .catch(e => { setError(e.message); setLoading(false) })
  }, [page, sort, direction])

  useEffect(() => { loadOrders() }, [loadOrders])

  useEffect(() => { setPage(0) }, [sort, direction])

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

  async function handleCancel(id) {
    setCancelling(id)
    try {
      await orderApi.cancel(id)
      loadOrders()
    } catch (e) {
      setError(e.message)
    } finally {
      setCancelling(null)
    }
  }

  if (error) return <p className="center error">Error: {error}</p>

  return (
    <div>
      <h1>Orders</h1>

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
                  <th>Items</th>
                  <th className="sortable" onClick={() => handleSort('totalPrice')}>Total{sortIcon('totalPrice')}</th>
                  <th className="sortable" onClick={() => handleSort('status')}>Status{sortIcon('status')}</th>
                  <th className="sortable" onClick={() => handleSort('createdAt')}>Created{sortIcon('createdAt')}</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan={5} className="center">Loading...</td></tr>
                ) : orders.length === 0 ? (
                  <tr><td colSpan={5} className="center">No orders found</td></tr>
                ) : (
                  orders.map(o => (
                    <tr key={o.id}>
                      <td>{o.items?.map(i => `${i.goodsName} x${i.quantity}`).join(', ')}</td>
                      <td className="num">{o.totalPrice?.toFixed(2)} RSD</td>
                      <td><span className={`status status-${o.status?.toLowerCase()}`}>{o.status}</span></td>
                      <td className="muted">{new Date(o.createdAt).toLocaleString()}</td>
                      <td>
                        {o.status === 'PLACED' && (
                          <button className="btn-danger-sm" onClick={() => handleCancel(o.id)} disabled={cancelling === o.id}>
                            {cancelling === o.id ? 'Cancelling...' : 'Cancel'}
                          </button>
                        )}
                      </td>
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
