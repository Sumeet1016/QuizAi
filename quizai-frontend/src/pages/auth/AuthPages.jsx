import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { authApi } from '../../api/index.js';
import { Loader } from '../../components/ui/index.jsx';
import toast from 'react-hot-toast';
import { useEffect } from 'react';

// ══════════════════════════════════════════════════════════════════════════
//  RegisterPage
// ══════════════════════════════════════════════════════════════════════════
export default function RegisterPage() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [showPw,  setShowPw]  = useState(false);
  const [done,    setDone]    = useState(false);

  const { register, handleSubmit, watch, formState: { errors } } = useForm();
  const password = watch('password');

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      await authApi.register({ name: data.name, email: data.email, password: data.password });
      setDone(true);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  if (done) return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900 p-8">
      <div className="card p-10 max-w-md w-full text-center animate-slide-up">
        <div className="text-5xl mb-4">📧</div>
        <h2 className="text-2xl font-black text-slate-900 dark:text-white mb-2">Check your email!</h2>
        <p className="text-slate-500 text-sm">
          We've sent a verification link to your email. Click it to activate your account.
        </p>
        <Link to="/login" className="btn-primary inline-flex mt-6">Go to Login</Link>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900 p-8">
      <div className="w-full max-w-md animate-slide-up">
        <div className="text-center mb-8">
          <div className="text-4xl font-black gradient-text mb-1">QuizAI</div>
          <h1 className="text-2xl font-black text-slate-900 dark:text-white">Create your account</h1>
          <p className="text-slate-500 text-sm mt-1">Start your NEET/JEE journey today — it's free</p>
        </div>

        <div className="card p-8">
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            {/* Name */}
            <div>
              <label className="label">Full Name</label>
              <input
                {...register('name', { required: 'Name is required', minLength: { value: 2, message: 'At least 2 characters' } })}
                placeholder="Arjun Sharma"
                className="input"
              />
              {errors.name && <p className="text-red-500 text-xs mt-1">{errors.name.message}</p>}
            </div>

            {/* Email */}
            <div>
              <label className="label">Email</label>
              <input
                {...register('email', {
                  required: 'Email is required',
                  pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Invalid email' }
                })}
                type="email"
                placeholder="arjun@example.com"
                className="input"
              />
              {errors.email && <p className="text-red-500 text-xs mt-1">{errors.email.message}</p>}
            </div>

            {/* Password */}
            <div>
              <label className="label">Password</label>
              <div className="relative">
                <input
                  {...register('password', {
                    required: 'Password is required',
                    minLength: { value: 8, message: 'Minimum 8 characters' },
                    pattern: {
                      value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/,
                      message: 'Must contain uppercase, lowercase and a number'
                    }
                  })}
                  type={showPw ? 'text' : 'password'}
                  placeholder="SecurePass@1"
                  className="input pr-10"
                />
                <button type="button" onClick={() => setShowPw(!showPw)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 text-sm">
                  {showPw ? '🙈' : '👁️'}
                </button>
              </div>
              {errors.password && <p className="text-red-500 text-xs mt-1">{errors.password.message}</p>}
            </div>

            {/* Confirm Password */}
            <div>
              <label className="label">Confirm Password</label>
              <input
                {...register('confirm', {
                  required: 'Please confirm your password',
                  validate: v => v === password || 'Passwords do not match'
                })}
                type="password"
                placeholder="••••••••"
                className="input"
              />
              {errors.confirm && <p className="text-red-500 text-xs mt-1">{errors.confirm.message}</p>}
            </div>

            <button type="submit" disabled={loading} className="btn-primary w-full justify-center py-3 mt-2">
              {loading ? <><Loader size="sm" /> Creating account…</> : 'Create Account'}
            </button>
          </form>

          <p className="text-center text-sm text-slate-500 mt-5">
            Already have an account?{' '}
            <Link to="/login" className="text-primary-600 font-semibold hover:underline">Log in</Link>
          </p>
        </div>
      </div>
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  ForgotPasswordPage
// ══════════════════════════════════════════════════════════════════════════
export function ForgotPasswordPage() {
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

// ══════════════════════════════════════════════════════════════════════════
//  ResetPasswordPage
// ══════════════════════════════════════════════════════════════════════════
export function ResetPasswordPage() {
  const [searchParams]        = useSearchParams();
  const token                 = searchParams.get('token');
  const navigate              = useNavigate();
  const [loading, setLoading] = useState(false);
  const [showPw,  setShowPw]  = useState(false);
  const { register, handleSubmit, watch, formState: { errors } } = useForm();
  const password = watch('newPassword');

  const onSubmit = async ({ newPassword }) => {
    if (!token) return toast.error('Invalid reset link');
    setLoading(true);
    try {
      await authApi.resetPassword({ token, newPassword });
      toast.success('Password reset successfully!');
      navigate('/login');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Reset failed. Link may have expired.');
    } finally {
      setLoading(false);
    }
  };

  if (!token) return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
      <div className="card p-10 text-center">
        <div className="text-5xl mb-4">❌</div>
        <p className="text-slate-600 dark:text-slate-300">Invalid or missing reset token.</p>
        <Link to="/forgot-password" className="btn-primary inline-flex mt-4">Request new link</Link>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900 p-8">
      <div className="w-full max-w-md animate-slide-up">
        <div className="card p-8">
          <h1 className="text-2xl font-black text-slate-900 dark:text-white mb-1">Reset your password</h1>
          <p className="text-slate-500 text-sm mb-6">Choose a strong new password.</p>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div>
              <label className="label">New Password</label>
              <div className="relative">
                <input
                  {...register('newPassword', {
                    required: 'Password is required',
                    minLength: { value: 8, message: 'Minimum 8 characters' },
                    pattern: { value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/, message: 'Must include uppercase, lowercase and digit' }
                  })}
                  type={showPw ? 'text' : 'password'}
                  placeholder="SecurePass@1"
                  className="input pr-10"
                />
                <button type="button" onClick={() => setShowPw(!showPw)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 text-sm">{showPw ? '🙈' : '👁️'}</button>
              </div>
              {errors.newPassword && <p className="text-red-500 text-xs mt-1">{errors.newPassword.message}</p>}
            </div>

            <div>
              <label className="label">Confirm New Password</label>
              <input
                {...register('confirm', { required: 'Please confirm', validate: v => v === password || 'Passwords do not match' })}
                type="password"
                placeholder="••••••••"
                className="input"
              />
              {errors.confirm && <p className="text-red-500 text-xs mt-1">{errors.confirm.message}</p>}
            </div>

            <button type="submit" disabled={loading} className="btn-primary w-full justify-center py-3">
              {loading ? <><Loader size="sm" /> Resetting…</> : 'Reset Password'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  VerifyEmailPage
// ══════════════════════════════════════════════════════════════════════════
export function VerifyEmailPage() {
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

export default RegisterPage;
