import { useState } from "react";
import { useDebounce } from "../../hooks";
import { usePagination } from "../../hooks";
import { useEffect } from "react";
import { PageLoader } from "../../components/ui";
import { ConfirmDialog } from "../../components/ui";
import { adminApi } from "../../api/index.js";
import clsx from "clsx";
import { Pagination } from "../../components/ui";
export default function ManageUsers() {
  const [users, setUsers] = useState([]);
  const [totalPages, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [confirmBan, setConfirmBan] = useState(null); // { id, name, banned }
  const debouncedSearch = useDebounce(search, 400);
  const { page, goToPage } = usePagination();

  const fetchUsers = () => {
    setLoading(true);
    adminApi
      .getUsers({ page, size: 20, search: debouncedSearch })
      .then((r) => {
        setUsers(r.data.data.content);
        setTotal(r.data.data.totalPages);
      })
      .catch(() => toast.error("Failed to load users"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchUsers();
  }, [page, debouncedSearch]);

  const handleBanToggle = async () => {
    if (!confirmBan) return;
    try {
      if (confirmBan.banned) {
        await adminApi.unbanUser(confirmBan.id);
        toast.success(`${confirmBan.name} has been unbanned.`);
      } else {
        await adminApi.banUser(confirmBan.id);
        toast.success(`${confirmBan.name} has been banned.`);
      }
      fetchUsers();
    } catch (err) {
      toast.error(err.response?.data?.message || "Action failed");
    } finally {
      setConfirmBan(null);
    }
  };

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          Manage Users 👥
        </h1>
        <span className="badge bg-primary-100 text-primary-700 px-3 py-1.5">
          {users.length} shown
        </span>
      </div>

      <div className="card p-4">
        <input
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Search by name or email…"
          className="input max-w-sm"
        />
      </div>

      {loading ? (
        <PageLoader />
      ) : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>User</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Joined</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td>
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs shrink-0">
                          {u.name?.[0] ?? "U"}
                        </div>
                        <div>
                          <p className="font-semibold text-slate-800 dark:text-slate-100 text-sm">
                            {u.name}
                          </p>
                          <p className="text-xs text-slate-400">{u.email}</p>
                        </div>
                      </div>
                    </td>
                    <td>
                      <span
                        className={clsx(
                          "badge",
                          u.role === "ADMIN" || u.role === "SUPER_ADMIN"
                            ? "bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400"
                            : "bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300",
                        )}
                      >
                        {u.role}
                      </span>
                    </td>
                    <td>
                      {!u.verified && (
                        <span className="badge bg-amber-100 text-amber-700 mr-1">
                          Unverified
                        </span>
                      )}
                      <span
                        className={clsx(
                          "badge",
                          u.banned
                            ? "bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400"
                            : "bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400",
                        )}
                      >
                        {u.banned ? "Banned" : "Active"}
                      </span>
                    </td>
                    <td className="text-xs text-slate-400">—</td>
                    <td>
                      {u.role === "STUDENT" && (
                        <button
                          onClick={() =>
                            setConfirmBan({
                              id: u.id,
                              name: u.name,
                              banned: u.banned,
                            })
                          }
                          className={clsx(
                            "text-xs font-semibold px-3 py-1 rounded-lg transition-colors",
                            u.banned
                              ? "bg-emerald-50 text-emerald-600 hover:bg-emerald-100"
                              : "bg-red-50 text-red-600 hover:bg-red-100",
                          )}
                        >
                          {u.banned ? "Unban" : "Ban"}
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination
            page={page}
            totalPages={totalPages}
            onPageChange={goToPage}
          />
        </>
      )}

      <ConfirmDialog
        open={!!confirmBan}
        title={confirmBan?.banned ? "Unban User" : "Ban User"}
        message={
          confirmBan?.banned
            ? `Are you sure you want to unban ${confirmBan?.name}? They will regain full access.`
            : `Are you sure you want to ban ${confirmBan?.name}? They will not be able to log in.`
        }
        confirmLabel={confirmBan?.banned ? "Yes, Unban" : "Yes, Ban"}
        danger={!confirmBan?.banned}
        onConfirm={handleBanToggle}
        onCancel={() => setConfirmBan(null)}
      />
    </div>
  );
}
