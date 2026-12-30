import { Alert } from 'react-bootstrap';

// Placeholder for pages built in the next chunks (U3–U5)
export default function ComingSoonPage({ title }: { title: string }) {
  return (
    <>
      <h1 className="mb-3">{title}</h1>
      <Alert variant="info">This page is coming in the next step.</Alert>
    </>
  );
}
