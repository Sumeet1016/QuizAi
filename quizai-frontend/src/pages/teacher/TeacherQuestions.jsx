import { useState, useEffect } from 'react';
import { teacherApi, questionApi, subjectsApi } from "../../api/index.js";
import { PageLoader, EmptyState } from '../../components/ui/index.jsx';
import clsx from 'clsx';
import toast from 'react-hot-toast';

export default function TeacherQuestions() {
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [subjects, setSubjects] = useState([]);
  const [chapters, setChapters] = useState([]);
  const [loadingChapters, setLoadingChapters] = useState(false);

  const [formData, setFormData] = useState({
    content: '',
    questionType: 'MCQ',
    difficulty: 'MEDIUM',
    explanation: '',
    topicTag: '',
    subjectId: '',
    chapterId: '',
    options: [
      { optionText: '', optionLabel: 'A', isCorrect: false },
      { optionText: '', optionLabel: 'B', isCorrect: false },
      { optionText: '', optionLabel: 'C', isCorrect: false },
      { optionText: '', optionLabel: 'D', isCorrect: false },
    ],
  });

  // Fetch subjects
  useEffect(() => {
    subjectsApi.getAll()
      .then(r => setSubjects(r.data.data ?? []))
      .catch(() => {});
  }, []);

  // Fetch questions
  const fetchQuestions = () => {
    setLoading(true);
    teacherApi.getMyQuestions()
      .then(r => setQuestions(r.data.data ?? r.data ?? []))
      .catch(() => toast.error('Failed to load questions'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchQuestions(); }, []);

  // Fetch chapters when subject changes
  const handleSubjectChange = (subjectId) => {
    setFormData({ ...formData, subjectId, chapterId: '' });
    if (!subjectId) {
      setChapters([]);
      return;
    }
    setLoadingChapters(true);
    subjectsApi.getChapters(subjectId)
      .then(r => setChapters(r.data.data ?? []))
      .catch(() => setChapters([]))
      .finally(() => setLoadingChapters(false));
  };

  const handleOptionChange = (index, field, value) => {
    const newOptions = [...formData.options];
    if (field === 'isCorrect') {
      newOptions.forEach((opt, i) => {
        opt.isCorrect = i === index;
      });
    } else {
      newOptions[index][field] = value;
    }
    setFormData({ ...formData, options: newOptions });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    // Validation
    if (!formData.content.trim()) {
      toast.error('Please enter question text');
      return;
    }
    if (!formData.chapterId) {
      toast.error('Please select a chapter');
      return;
    }
    if (!formData.topicTag.trim()) {
      toast.error('Please enter a topic tag');
      return;
    }
    const hasCorrect = formData.options.some(opt => opt.isCorrect);
    if (!hasCorrect) {
      toast.error('Please mark at least one option as correct');
      return;
    }
    const allOptionsFilled = formData.options.every(opt => opt.optionText.trim());
    if (!allOptionsFilled) {
      toast.error('Please fill all option texts');
      return;
    }

    setSubmitting(true);
    try {
      const payload = {
        content: formData.content,
        questionType: formData.questionType,
        difficulty: formData.difficulty,
        explanation: formData.explanation || '',
        topicTag: formData.topicTag,
        chapterId: parseInt(formData.chapterId),
        options: formData.options.map(opt => ({
          optionText: opt.optionText,
          optionLabel: opt.optionLabel,
          isCorrect: opt.isCorrect,
        })),
      };

      await questionApi.create(payload);  // Uses the same endpoint as admin
      toast.success('Question added successfully!');
      setShowForm(false);
      resetForm();
      fetchQuestions();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to add question');
    } finally {
      setSubmitting(false);
    }
  };

  const resetForm = () => {
    setFormData({
      content: '',
      questionType: 'MCQ',
      difficulty: 'MEDIUM',
      explanation: '',
      topicTag: '',
      subjectId: '',
      chapterId: '',
      options: [
        { optionText: '', optionLabel: 'A', isCorrect: false },
        { optionText: '', optionLabel: 'B', isCorrect: false },
        { optionText: '', optionLabel: 'C', isCorrect: false },
        { optionText: '', optionLabel: 'D', isCorrect: false },
      ],
    });
    setChapters([]);
  };

  if (loading) return <PageLoader />;

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">My Question Bank</h1>
        <button onClick={() => setShowForm(!showForm)} className="btn-primary">
          {showForm ? '✕ Cancel' : '+ Add Question'}
        </button>
      </div>

      {/* Add Question Form */}
      {showForm && (
        <div className="card p-6">
          <h2 className="text-lg font-bold mb-4 text-slate-900 dark:text-white">Add New Question</h2>
          <form onSubmit={handleSubmit} className="space-y-4 max-w-3xl">
            {/* Question Text */}
            <div>
              <label className="label">Question *</label>
              <textarea
                value={formData.content}
                onChange={e => setFormData({ ...formData, content: e.target.value })}
                className="input"
                rows={3}
                placeholder="Enter your question here..."
              />
            </div>

            {/* Subject */}
            <div>
              <label className="label">Subject *</label>
              <select
                value={formData.subjectId}
                onChange={e => handleSubjectChange(e.target.value)}
                className="input"
              >
                <option value="">Select Subject</option>
                {subjects.map(s => (
                  <option key={s.id} value={s.id}>{s.name}</option>
                ))}
              </select>
            </div>

            {/* Chapter */}
            <div>
              <label className="label">Chapter *</label>
              <select
                value={formData.chapterId}
                onChange={e => setFormData({ ...formData, chapterId: e.target.value })}
                className="input"
                disabled={!formData.subjectId || loadingChapters}
              >
                <option value="">Select Chapter</option>
                {chapters.map(c => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
              {loadingChapters && <p className="text-xs text-slate-400 mt-1">Loading chapters...</p>}
            </div>

            {/* Type & Difficulty */}
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="label">Type *</label>
                <select
                  value={formData.questionType}
                  onChange={e => setFormData({ ...formData, questionType: e.target.value })}
                  className="input"
                >
                  <option value="MCQ">Multiple Choice</option>
                  <option value="TRUE_FALSE">True/False</option>
                </select>
              </div>
              <div>
                <label className="label">Difficulty *</label>
                <select
                  value={formData.difficulty}
                  onChange={e => setFormData({ ...formData, difficulty: e.target.value })}
                  className="input"
                >
                  <option value="EASY">Easy</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HARD">Hard</option>
                </select>
              </div>
            </div>

            {/* Topic Tag */}
            <div>
              <label className="label">Topic Tag *</label>
              <input
                value={formData.topicTag}
                onChange={e => setFormData({ ...formData, topicTag: e.target.value })}
                className="input"
                placeholder="e.g., Newton's Laws, Photosynthesis"
              />
            </div>

            {/* Explanation */}
            <div>
              <label className="label">Explanation (Optional)</label>
              <textarea
                value={formData.explanation}
                onChange={e => setFormData({ ...formData, explanation: e.target.value })}
                className="input"
                rows={2}
                placeholder="Explain why the answer is correct..."
              />
            </div>

            {/* Options */}
            <div>
              <label className="label">Options *</label>
              <div className="space-y-2">
                {formData.options.map((opt, idx) => (
                  <div key={idx} className="flex gap-2 items-center">
                    <span className="w-8 font-bold text-center">{opt.optionLabel}</span>
                    <input
                      type="text"
                      value={opt.optionText}
                      onChange={e => handleOptionChange(idx, 'optionText', e.target.value)}
                      className="input flex-1"
                      placeholder={`Option ${opt.optionLabel}`}
                    />
                    <label className="flex items-center gap-1 cursor-pointer whitespace-nowrap">
                      <input
                        type="radio"
                        name="correctOption"
                        checked={opt.isCorrect}
                        onChange={() => handleOptionChange(idx, 'isCorrect', true)}
                      />
                      <span className="text-sm">Correct</span>
                    </label>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex gap-3 pt-2">
              <button type="submit" disabled={submitting} className="btn-primary">
                {submitting ? 'Adding...' : 'Add Question'}
              </button>
              <button type="button" onClick={() => setShowForm(false)} className="btn-secondary">
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Questions List */}
      {questions.length === 0 && !showForm ? (
        <EmptyState emoji="📝" title="No questions yet" description="Add your first question to start building quizzes" />
      ) : (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr><th>Question</th><th>Type</th><th>Difficulty</th><th>Topic</th></tr>
            </thead>
            <tbody>
              {questions.map(q => (
                <tr key={q.id}>
                  <td className="max-w-md">
                    <p className="text-sm font-medium text-slate-800 dark:text-slate-100 truncate">{q.content}</p>
                  </td>
                  <td><span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">{q.questionType}</span></td>
                  <td>
                    <span className={clsx('badge text-xs',
                      q.difficulty === 'EASY' ? 'badge-easy' : q.difficulty === 'MEDIUM' ? 'badge-medium' : 'badge-hard'
                    )}>{q.difficulty}</span>
                  </td>
                  <td className="text-xs text-slate-400">{q.topicTag || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}