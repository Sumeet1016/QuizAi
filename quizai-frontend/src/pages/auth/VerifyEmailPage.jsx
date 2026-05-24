export default  function VerifyEmailPage() {
  const [searchParams] = useSearchParams();
  const token          = searchParams.get('token');
  const [status, setStatus] = useState('loading'); // loading | success | error
  const [message, setMessage] = useState('');

  useEffect(() => {
    if (!token) { setStatus('error'); setMessage('No verification token found.'); return; }
    authApi.verifyEmail(token)
      .then(r => { setStatus('success'); setMessage(r.data.data); })
      .catch(err => { setStatus('error'); setMessage(err.response?.data?.message || 'Verification failed.'); });
  }, [token]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900 p-8">
      <div className="card p-12 max-w-md w-full text-center animate-slide-up">
        {status === 'loading' && (<><div className="text-5xl mb-4 animate-spin-slow">⚙️</div><p className="text-slate-500">Verifying your email…</p></>)}
        {status === 'success' && (
          <>
            <div className="text-5xl mb-4">✅</div>
            <h2 className="text-2xl font-black text-slate-900 dark:text-white mb-2">Email Verified!</h2>
            <p className="text-slate-500 text-sm mb-6">{message}</p>
            <Link to="/login" className="btn-primary inline-flex">Go to Login →</Link>
          </>
        )}
        {status === 'error' && (
          <>
            <div className="text-5xl mb-4">❌</div>
            <h2 className="text-xl font-black text-red-600 mb-2">Verification Failed</h2>
            <p className="text-slate-500 text-sm mb-6">{message}</p>
            <Link to="/login" className="btn-secondary inline-flex">Back to Login</Link>
          </>
        )}
      </div>
    </div>
  );
}