import { Button, Container, Nav, Navbar } from 'react-bootstrap';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

// The links change with the role. This is only convenience:
// the BACKEND is what actually enforces who can do what.
export default function AppNavbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <Navbar bg="dark" data-bs-theme="dark" expand="md" className="mb-4">
      <Container>
        <Navbar.Brand as={NavLink} to="/">Lymyni Face &amp; Body Art</Navbar.Brand>
        <Navbar.Toggle aria-controls="main-nav" />
        <Navbar.Collapse id="main-nav">
          <Nav className="me-auto">
            <Nav.Link as={NavLink} to="/" end>Shop</Nav.Link>
            {user?.role === 'CUSTOMER' && (
              <Nav.Link as={NavLink} to="/orders">My orders</Nav.Link>
            )}
            {(user?.role === 'ADMIN' || user?.role === 'VENDOR') && (
              <Nav.Link as={NavLink} to="/manage/products">Manage products</Nav.Link>
            )}
            {user?.role === 'ADMIN' && (
              <>
                <Nav.Link as={NavLink} to="/admin/vendors">Vendors</Nav.Link>
                <Nav.Link as={NavLink} to="/admin/customers">Customers</Nav.Link>
                <Nav.Link as={NavLink} to="/orders">All orders</Nav.Link>
              </>
            )}
          </Nav>
          <Nav className="align-items-md-center gap-2">
            {user ? (
              <>
                <Navbar.Text>
                  Signed in as <strong>{user.username}</strong> ({user.role.toLowerCase()})
                </Navbar.Text>
                <Button variant="outline-light" size="sm" onClick={handleLogout}>Log out</Button>
              </>
            ) : (
              <Nav.Link as={NavLink} to="/login">Log in</Nav.Link>
            )}
          </Nav>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
}
