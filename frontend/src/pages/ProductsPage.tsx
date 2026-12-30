import { useEffect, useState } from 'react';
import { Alert, Badge, Spinner, Table } from 'react-bootstrap';
import { apiFetch, ApiError } from '../services/api';
import type { Product } from '../types';

// Temporary product table from U1. U3 turns this into the real shop (cards + cart).
export default function ProductsPage() {
  const [products, setProducts] = useState<Product[]>([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    apiFetch<Product[]>('/api/products')
      .then(setProducts)
      .catch((e) => setError(e instanceof ApiError ? e.message : 'Could not load products.'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Spinner animation="border" />;
  if (error) return <Alert variant="danger">{error}</Alert>;

  return (
    <>
      <h1 className="mb-3">Shop</h1>
      <Table striped hover responsive>
        <thead>
          <tr><th>SKU</th><th>Name</th><th>Category</th><th>Price</th><th>Left</th><th>Status</th></tr>
        </thead>
        <tbody>
          {products.map((p) => (
            <tr key={p.id}>
              <td>{p.sku}</td>
              <td>{p.name}</td>
              <td>{p.categoryName}</td>
              <td>${p.price.toFixed(2)}</td>
              <td>{p.quantity}</td>
              <td>
                <Badge bg={p.status === 'IN_STOCK' ? 'success' : 'secondary'}>
                  {p.status === 'IN_STOCK' ? 'Available' : p.categoryName.includes('Class') ? 'Class full' : 'Sold out'}
                </Badge>
              </td>
            </tr>
          ))}
        </tbody>
      </Table>
    </>
  );
}
