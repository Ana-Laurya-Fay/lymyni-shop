import { Container } from 'react-bootstrap';
import { BrowserRouter, Route, Routes } from 'react-router-dom';
import AppNavbar from './components/AppNavbar';
import RequireRole from './components/RequireRole';
import { AuthProvider } from './context/AuthProvider';
import ComingSoonPage from './pages/ComingSoonPage';
import LoginPage from './pages/LoginPage';
import ProductsPage from './pages/ProductsPage';

// The patch bay of the UI: each URL is routed to one page
export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <AppNavbar />
        <Container className="pb-5">
          <Routes>
            <Route path="/" element={<ProductsPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/orders" element={
              <RequireRole roles={['CUSTOMER', 'ADMIN']}><ComingSoonPage title="Orders" /></RequireRole>
            } />
            <Route path="/manage/products" element={
              <RequireRole roles={['ADMIN', 'VENDOR']}><ComingSoonPage title="Manage products" /></RequireRole>
            } />
            <Route path="/admin/vendors" element={
              <RequireRole roles={['ADMIN']}><ComingSoonPage title="Vendors" /></RequireRole>
            } />
            <Route path="/admin/customers" element={
              <RequireRole roles={['ADMIN']}><ComingSoonPage title="Customers" /></RequireRole>
            } />
            <Route path="*" element={<ComingSoonPage title="Page not found" />} />
          </Routes>
        </Container>
      </BrowserRouter>
    </AuthProvider>
  );
}
