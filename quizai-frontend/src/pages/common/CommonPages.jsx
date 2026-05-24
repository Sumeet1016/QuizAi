import { Link } from 'react-router-dom';

// ══════════════════════════════════════════════════════════════════════════
//  LandingPage
// ══════════════════════════════════════════════════════════════════════════
export default function LandingPage() {
  const features = [
    { icon: '✨', title: 'AI-Powered MCQs',      desc: 'Paste any notes. Get exam-ready questions instantly.' },
    { icon: '⏱️', title: 'Timed Mock Tests',      desc: 'Simulate real NEET/JEE exam pressure with auto-submit.' },
    { icon: '📊', title: 'Performance Analytics', desc: 'Identify weak topics and track your improvement over time.' },
    { icon: '🏆', title: 'Global Leaderboard',    desc: 'Compete with thousands of students across India.' },
    { icon: '🔖', title: 'Smart Bookmarks',       desc: 'Save tricky questions and revisit them anytime.' },
    { icon: '📧', title: 'Progress Reports',      desc: 'Get detailed score analysis delivered to your email.' },
  ];

  return (
    <div className="min-h-screen bg-white dark:bg-slate-900">
      {/* Navbar */}
      <nav className="flex items-center justify-between px-8 py-5 border-b border-slate-100 dark:border-slate-800">
        <span className="text-2xl font-black gradient-text">QuizAI</span>
        <div className="flex items-center gap-4">
          <Link to="/login"    className="text-sm font-semibold text-slate-600 dark:text-slate-300 hover:text-primary-700 transition-colors">Login</Link>
          <Link to="/register" className="btn-primary py-2 px-5 text-sm">Get Started Free</Link>
        </div>
      </nav>

      {/* Hero */}
      <div className="relative overflow-hidden">
        <div className="absolute inset-0 bg-gradient-to-br from-primary-50 to-purple-50 dark:from-primary-950 dark:to-purple-950 opacity-50" />
        <div className="relative max-w-5xl mx-auto px-8 py-24 text-center">
          <div className="inline-flex items-center gap-2 bg-primary-100 dark:bg-primary-900/40 text-primary-700 dark:text-primary-300 px-4 py-2 rounded-full text-sm font-semibold mb-6">
            🚀 Trusted by 10,000+ NEET & JEE aspirants
          </div>
          <h1 className="text-5xl md:text-6xl font-black text-slate-900 dark:text-white leading-tight mb-6">
            The Smartest Way to<br />
            <span className="gradient-text">Crack NEET & JEE</span>
          </h1>
          <p className="text-xl text-slate-500 dark:text-slate-400 max-w-2xl mx-auto mb-10 leading-relaxed">
            Paste your chapter notes and our AI instantly generates high-quality MCQs, just like your actual exam. Study smarter, not harder.
          </p>
          <div className="flex flex-wrap justify-center gap-4">
            <Link to="/register" className="btn-primary py-4 px-10 text-base">Start for Free →</Link>
            <Link to="/login"    className="btn-secondary py-4 px-10 text-base">Login</Link>
          </div>
        </div>
      </div>

      {/* Features */}
      <div className="max-w-6xl mx-auto px-8 py-20">
        <h2 className="text-3xl font-black text-center text-slate-900 dark:text-white mb-12">
          Everything you need to ace the exam
        </h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {features.map(f => (
            <div key={f.title} className="card p-6 hover:shadow-lg hover:-translate-y-1 transition-all">
              <div className="text-3xl mb-4">{f.icon}</div>
              <h3 className="font-bold text-slate-900 dark:text-white mb-2">{f.title}</h3>
              <p className="text-slate-500 text-sm leading-relaxed">{f.desc}</p>
            </div>
          ))}
        </div>
      </div>

      {/* CTA */}
      <div className="bg-gradient-to-r from-primary-700 to-accent-500 py-20 text-center">
        <h2 className="text-3xl font-black text-white mb-4">Ready to crack NEET/JEE?</h2>
        <p className="text-primary-200 mb-8">Join thousands of students already using QuizAI</p>
        <Link to="/register" className="inline-flex items-center gap-2 bg-white text-primary-700 font-black px-10 py-4 rounded-xl hover:bg-primary-50 transition-colors text-base">
          Get Started Free →
        </Link>
      </div>

      {/* Footer */}
      <footer className="text-center py-8 text-sm text-slate-400 border-t border-slate-100 dark:border-slate-800">
        © 2024 QuizAI. Built for NEET & JEE aspirants across India.
      </footer>
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  NotFoundPage
// ══════════════════════════════════════════════════════════════════════════
export function NotFoundPage() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
      <div className="text-center animate-slide-up">
        <div className="text-8xl mb-6">🔍</div>
        <h1 className="text-6xl font-black text-slate-900 dark:text-white mb-2">404</h1>
        <p className="text-xl text-slate-500 mb-8">Oops! This page doesn't exist.</p>
        <Link to="/dashboard" className="btn-primary py-3 px-8">← Back to Dashboard</Link>
      </div>
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  UnauthorizedPage
// ══════════════════════════════════════════════════════════════════════════
export function UnauthorizedPage() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
      <div className="text-center animate-slide-up">
        <div className="text-8xl mb-6">🚫</div>
        <h1 className="text-3xl font-black text-slate-900 dark:text-white mb-2">Access Denied</h1>
        <p className="text-slate-500 mb-8">You don't have permission to view this page.</p>
        <Link to="/dashboard" className="btn-primary py-3 px-8">← Back to Dashboard</Link>
      </div>
    </div>
  );
}

export default LandingPage;
