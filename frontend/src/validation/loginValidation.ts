// Frontend validation (spec §7): checked BEFORE anything is sent to the backend.
// The backend validates again on its own; this is for fast, clear feedback.

export type LoginForm = {
  username: string;
  password: string;
};

export type LoginErrors = Partial<Record<keyof LoginForm, string>>;

export function validateLogin(form: LoginForm): LoginErrors {
  const errors: LoginErrors = {};
  const username = form.username.trim();

  if (!username) {
    errors.username = 'Username is required.';
  } else if (username.length < 3 || username.length > 50) {
    errors.username = 'Username must be 3 to 50 characters.';
  }

  if (!form.password) {
    errors.password = 'Password is required.';
  } else if (form.password.length < 8) {
    errors.password = 'Password must be at least 8 characters.';
  }

  return errors;
}
