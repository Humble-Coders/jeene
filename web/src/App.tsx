import { Navigate, Route, Routes } from 'react-router-dom';
import { CodeEntry } from './screens/CodeEntry';
import { TestRoute } from './screens/TestScreen';

export function App(): JSX.Element {
  return (
    <Routes>
      <Route path="/" element={<CodeEntry />} />
      {/* The link the phone app hands over. Every paper setting is an optional query param. */}
      <Route path="/t/:code" element={<TestRoute />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
