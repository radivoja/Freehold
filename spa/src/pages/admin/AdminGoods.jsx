import { useState, useEffect, useCallback } from 'react'
import { goodsApi } from '../../api'

const PAGE_SIZE = 10

export default function AdminGoods() {
  const [goods, setGoods] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [search, setSearch] = useState('')
  const [sort, setSort] = useState('name')
  const [direction, setDirection] = useState('asc')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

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
  useEffect(() => { setPage(0) }, [sort, direction, search])

  function handleSort(col) {
    if (sort === col) setDirection(d => d === 'asc' ? 'desc' : 'asc')
    else { setSort(col); setDirection('asc') }
  }

  function sortIcon(col) {
    if (sort !== col) return ' ↕'
    return direction === 'asc' ? ' ↑' : ' ↓'
  }

  if (error) return <p className="center error">Error: {error}</p>

  return (
    <div>
      <div className="search-bar">
        <input className="search-input" placeholder="Search goods..." value={search}
          onChange={e => setSearch(e.target.value)} />
      </div>
      <p className="muted">
        {totalElements} goods total
        {totalPages > 1 && ` · Page ${page + 1} of ${totalPages}`}
      </p>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th className="sortable" onClick={() => handleSort('name')}>Name{sortIcon('name')}</th>
              <th className="sortable" onClick={() => handleSort('category')}>Category{sortIcon('category')}</th>
              <th>Subcategory</th>
              <th className="sortable" onClick={() => handleSort('price')}>Price{sortIcon('price')}</th>
              <th className="sortable" onClick={() => handleSort('quantityAvailable')}>Available{sortIcon('quantityAvailable')}</th>
              <th className="sortable" onClick={() => handleSort('quantityForMarket')}>On Market{sortIcon('quantityForMarket')}</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={6} className="center">Loading...</td></tr>
            ) : goods.length === 0 ? (
              <tr><td colSpan={6} className="center">No goods found</td></tr>
            ) : (
              goods.map(g => (
                <tr key={g.id}>
                  <td>{g.name}</td>
                  <td><span className="tag">{g.category}</span></td>
                  <td><span className="tag">{g.subcategory}</span></td>
                  <td className="num">{g.price?.toFixed(2)} RSD</td>
                  <td className="num">{g.quantityAvailable}</td>
                  <td className="num">{g.quantityForMarket}</td>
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
