import { useState } from 'react';
import type { FormEvent } from 'react';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { ApiError } from '../services/api';
import { validateLogin } from '../validation/loginValidation';
import type { LoginErrors, LoginForm } from '../validation/loginValidation';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState<LoginForm>({ username: '', password: '' });
  const [errors, setErrors] = useState<LoginErrors>({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  function update(field: keyof LoginForm, value: string) {
    setForm({ ...form, [field]: value });
    setErrors({ ...errors, [field]: undefined }); // clear that field's message while typing
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setServerError('');

    const found = validateLogin(form);
    setErrors(found);
    if (Object.keys(found).length > 0) return; // stop: nothing is sent to the backend

    setSubmitting(true);
    try {
      await login(form.username.trim(), form.password);
      const from = (location.state as { from?: string } | null)?.from ?? '/';
      navigate(from, { replace: true });
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        setServerError('Wrong username or password.');
      } else if (error instanceof ApiError) {
        setServerError(error.message);
      } else {
        setServerError('Something went wrong. Please try again.');
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Card className="mx-auto shadow-sm" style={{ maxWidth: 420 }}>
      <Card.Body>
        <Card.Title as="h2" className="mb-3">Log in</Card.Title>
        {serverError && <Alert variant="danger">{serverError}</Alert>}

        {/* noValidate: we show our own messages instead of the browser's */}
        <Form noValidate onSubmit={handleSubmit}>
          <Form.Group className="mb-3" controlId="username">
            <Form.Label>Username</Form.Label>
            <Form.Control
              value={form.username}
              onChange={(e) => update('username', e.target.value)}
              isInvalid={!!errors.username}
              autoComplete="username"
            />
            <Form.Control.Feedback type="invalid">{errors.username}</Form.Control.Feedback>
          </Form.Group>

          <Form.Group className="mb-3" controlId="password">
            <Form.Label>Password</Form.Label>
            <Form.Control
              type="password"
              value={form.password}
              onChange={(e) => update('password', e.target.value)}
              isInvalid={!!errors.password}
              autoComplete="current-password"
            />
            <Form.Control.Feedback type="invalid">{errors.password}</Form.Control.Feedback>
          </Form.Group>

          <Button type="submit" className="w-100" disabled={submitting}>
            {submitting ? 'Logging in…' : 'Log in'}
          </Button>
        </Form>

        <Form.Text className="d-block mt-3">
          Demo accounts: <code>admin</code>, <code>lymyni</code> (vendor), <code>emma</code> (customer).
          Password: <code>Test1234!</code>
        </Form.Text>
      </Card.Body>
    </Card>
  );
}
