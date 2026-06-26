import { useState } from "react";
import { studentClassroomApi } from "../../api/index.js";
import toast from "react-hot-toast";

export default function JoinClassroom({ onJoined }) {
  const [code, setCode] = useState("");
  const [loading, setLoading] = useState(false);

  const handleJoin = async (e) => {
    e.preventDefault();
    if (!code.trim()) return;
    setLoading(true);
    try {
      await studentClassroomApi.joinClassroom(code.trim().toUpperCase());
      toast.success("Joined classroom successfully!");
      setCode("");
      if (onJoined) onJoined();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to join classroom");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card p-5">
      <h3 className="font-bold text-slate-900 dark:text-white mb-3">
        Join a Classroom
      </h3>
      <form onSubmit={handleJoin} className="flex gap-3">
        <input
          value={code}
          onChange={(e) => setCode(e.target.value.toUpperCase())}
          placeholder="Enter join code (e.g., ABC123)"
          className="input flex-1"
          maxLength={6}
        />
        <button type="submit" disabled={loading} className="btn-primary">
          {loading ? "Joining..." : "Join"}
        </button>
      </form>
    </div>
  );
}
