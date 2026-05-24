export default function ResetPasswordPage() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get("token");
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [showPw, setShowPw] = useState(false);
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm();
  const password = watch("newPassword");

  const onSubmit = async ({ newPassword }) => {
    if (!token) return toast.error("Invalid reset link");
    setLoading(true);
    try {
      await authApi.resetPassword({ token, newPassword });
      toast.success("Password reset successfully!");
      navigate("/login");
    } catch (err) {
      toast.error(
        err.response?.data?.message || "Reset failed. Link may have expired.",
      );
    } finally {
      setLoading(false);
    }
  };

  if (!token)
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
        <div className="card p-10 text-center">
          <div className="text-5xl mb-4">❌</div>
          <p className="text-slate-600 dark:text-slate-300">
            Invalid or missing reset token.
          </p>
          <Link to="/forgot-password" className="btn-primary inline-flex mt-4">
            Request new link
          </Link>
        </div>
      </div>
    );

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900 p-8">
      <div className="w-full max-w-md animate-slide-up">
        <div className="card p-8">
          <h1 className="text-2xl font-black text-slate-900 dark:text-white mb-1">
            Reset your password
          </h1>
          <p className="text-slate-500 text-sm mb-6">
            Choose a strong new password.
          </p>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div>
              <label className="label">New Password</label>
              <div className="relative">
                <input
                  {...register("newPassword", {
                    required: "Password is required",
                    minLength: { value: 8, message: "Minimum 8 characters" },
                    pattern: {
                      value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/,
                      message: "Must include uppercase, lowercase and digit",
                    },
                  })}
                  type={showPw ? "text" : "password"}
                  placeholder="SecurePass@1"
                  className="input pr-10"
                />
                <button
                  type="button"
                  onClick={() => setShowPw(!showPw)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 text-sm"
                >
                  {showPw ? "🙈" : "👁️"}
                </button>
              </div>
              {errors.newPassword && (
                <p className="text-red-500 text-xs mt-1">
                  {errors.newPassword.message}
                </p>
              )}
            </div>

            <div>
              <label className="label">Confirm New Password</label>
              <input
                {...register("confirm", {
                  required: "Please confirm",
                  validate: (v) => v === password || "Passwords do not match",
                })}
                type="password"
                placeholder="••••••••"
                className="input"
              />
              {errors.confirm && (
                <p className="text-red-500 text-xs mt-1">
                  {errors.confirm.message}
                </p>
              )}
            </div>

            <button
              type="submit"
              disabled={loading}
              className="btn-primary w-full justify-center py-3"
            >
              {loading ? (
                <>
                  <Loader size="sm" /> Resetting…
                </>
              ) : (
                "Reset Password"
              )}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
