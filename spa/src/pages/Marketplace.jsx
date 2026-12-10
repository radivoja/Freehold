import { useState, useEffect, useCallback } from 'react'
import { marketplaceApi } from '../api'
import { useAuth } from '../auth/AuthContext'
import { useCart } from '../cart/CartContext'

const PAGE_SIZE = 10

export default function Marketplace() {
  const { role } = useAuth()
  const { addItem } = useCart()
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [search, setSearch] = useState('')
  const [sort, setSort] = useState('name')
  const [direction, setDirection] = useState('asc')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  const loadItems = useCallback(() => {
    setLoading(true)
    marketplaceApi.getAll({ page, size: PAGE_SIZE, sort, direction, search: search || undefined })
      .then(data => {
        setItems(data.content || [])
        setTotalPages(data.totalPages || 0)
        setTotalElements(data.totalElements || 0)
        setLoading(false)
      })
      .catch(e => { setError(e.message); setLoading(false) })
  }, [page, sort, direction, search])

  useEffect(() => { loadItems() }, [loadItems])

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

  if (error) return <p className="center error">Error: {error}</p>

  return (
    <div>
      <h1>Marketplace</h1>
      <p className="muted">Browse and buy artisan goods from Serbian landowners</p>

      <div className="search-bar">
        <input
          type="text"
          placeholder="Search products by name..."
          value={search}
          onChange={e => setSearch(e.target.value)}
          className="search-input"
        />
      </div>

      <p className="muted">
        Showing {items.length} of {totalElements} items
        {totalPages > 1 && ` · Page ${page + 1} of ${totalPages}`}
      </p>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th className="sortable" onClick={() => handleSort('name')}>Name{sortIcon('name')}</th>
              <th>Type</th>
              <th>Seller</th>
              <th className="sortable" onClick={() => handleSort('price')}>Price{sortIcon('price')}</th>
              <th className="sortable" onClick={() => handleSort('quantityForMarket')}>Qty{sortIcon('quantityForMarket')}</th>
              {role === 'CUSTOMER' && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={role === 'CUSTOMER' ? 6 : 5} className="center">Loading...</td></tr>
            ) : items.length === 0 ? (
              <tr><td colSpan={role === 'CUSTOMER' ? 6 : 5} className="center">No items on the market yet</td></tr>
            ) : (
              items.map((m, i) => (
                <tr key={m.id || i}>
                  <td>{m.name}</td>
                  <td><span className="tag">{m.subcategory?.replace(/_/g, ' ')}</span></td>
                  <td>{m.sellerName || m.ownerId?.slice(0, 8)}</td>
                  <td className="num">{m.price?.toFixed(2)} RSD</td>
                  <td className="num">{m.quantityForMarket}</td>
                  {role === 'CUSTOMER' && (
                    <td>
                      <button
                        className="btn-primary"
                        style={{ padding: '0.2rem 0.5rem', fontSize: '0.78rem' }}
                        onClick={() => addItem({ id: m.id, name: m.name, sellerId: m.ownerId, price: m.price })}
                      >
                        Add to Cart
                      </button>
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
