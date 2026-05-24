export default function ForgotPasswordPage() {
  const [loading, setLoading] = useState(false);
  const [sent,    setSent]    = useState(false);
  const { register, handleSubmit, formState: { errors } } = useForm();

  const onSubmit = async ({ email }) => {
    setLoading(true);
    try {
      await authApi.forgotPassword(email);
      setSent(true);
    } catch {
      // Always show success to prevent email enumeration
      setSent(true);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900 p-8">
      <div className="w-full max-w-md animate-slide-up">
        <Link to="/login" className="inline-flex items-center gap-2 text-sm text-slate-500 hover:text-slate-800 dark:hover:text-slate-200 mb-6">
          ← Back to login
        </Link>

        {sent ? (
          <div className="card p-10 text-center">
            <div className="text-5xl mb-4">📬</div>
            <h2 className="text-xl font-black text-slate-900 dark:text-white mb-2">Email sent!</h2>
            <p className="text-slate-500 text-sm">
              If an account exists with that email, you'll receive a password reset link shortly.
            </p>
            <Link to="/login" className="btn-primary inline-flex mt-6">Back to login</Link>
          </div>
        ) : (
          <div className="card p-8">
            <h1 className="text-2xl font-black text-slate-900 dark:text-white mb-1">Forgot password?</h1>
            <p className="text-slate-500 text-sm mb-6">Enter your email and we'll send you a reset link.</p>

            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
              <div>
                <label className="label">Email address</label>
                <input
                  {...register('email', { required: 'Email is required', pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Invalid email' } })}
                  type="email"
                  placeholder="arjun@example.com"
                  className="input"
                />
                {errors.email && <p className="text-red-500 text-xs mt-1">{errors.email.message}</p>}
              </div>
              <button type="submit" disabled={loading} className="btn-primary w-full justify-center py-3">
                {loading ? <><Loader size="sm" /> Sending…</> : 'Send Reset Link'}
              </button>
            </form>
          </div>
        )}
      </div>
    </div>
  );
}