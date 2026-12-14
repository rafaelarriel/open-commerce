import { useEffect, useState } from 'react';
import { checkHealth } from './backend';

export default function App() {
  const [status, setStatus] = useState<'loading' | 'healthy' | 'unavailable'>('loading');
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    let active = true;
    checkHealth().then(ok => { if (active) setStatus(ok ? 'healthy' : 'unavailable'); }).catch(() => { if (active) setStatus('unavailable'); });
    return () => { active = false; };
  }, [attempt]);
  return <main>{status === 'loading' ? 'Connecting...' : status === 'healthy' ? 'OK' : <div>Unavailable <button onClick={() => { setStatus('loading'); setAttempt(value => value + 1); }}>Retry</button></div>}</main>;
}
