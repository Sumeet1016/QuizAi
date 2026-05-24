export default function DifficultyBadge({ difficulty }) {
  const map = {
    EASY:   'badge badge-easy',
    MEDIUM: 'badge badge-medium',
    HARD:   'badge badge-hard',
  };
  return (
    <span className={map[difficulty] ?? 'badge'}>
      {difficulty}
    </span>
  );
}