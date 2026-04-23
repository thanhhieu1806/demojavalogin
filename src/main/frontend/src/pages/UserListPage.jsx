import { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import UserFormModal from '../components/UserFormModal';
import UserDetailModal from '../components/UserDetailModal';
import ConfirmDialog from '../components/ConfirmDialog';

const STATUS_LABEL = {
    ACT: { text: 'Hoat dong', cls: 'badge-act' },
    TEMP_LOCK: { text: 'Tam khoa', cls: 'badge-lock' },
    DELETED: { text: 'Da xoa', cls: 'badge-del' },
};

const STATUS_DOT = {
    ACT: { cls: 'status-dot-online', title: 'Hoat dong' },
    TEMP_LOCK: { cls: 'status-dot-lock', title: 'Tam khoa' },
    DELETED: { cls: 'status-dot-deleted', title: 'Da xoa' },
};

const ROLE_LABEL = {
    ADMIN: { text: 'Admin', cls: 'role-admin' },
    USER: { text: 'User', cls: 'role-user' },
    REPORT: { text: 'Report', cls: 'role-viewer' },
};

export default function UserListPage() {
    const { user: me, logout } = useAuth();
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [search, setSearch] = useState('');
    const [filterStatus, setFilterStatus] = useState('ALL');
    const [filterRole, setFilterRole] = useState('ALL');

    const [showAdd, setShowAdd] = useState(false);
    const [editUser, setEditUser] = useState(null);
    const [detailUser, setDetailUser] = useState(null);
    const [confirmDel, setConfirmDel] = useState(null);
    const [confirmUnlock, setConfirmUnlock] = useState(null);
    const [confirmReset, setConfirmReset] = useState(false);
    const [resetting, setResetting] = useState(false);
    const [toast, setToast] = useState(null);

    const isAdmin = me?.role === 'ADMIN';
    const currentUser = users.find(u => u.username === me?.username);

    const renderAvatar = (username, status, sizeClass = 'avatar-sm') => {
        const dot = STATUS_DOT[status] || STATUS_DOT.ACT;
        return (
            <div className={`avatar-wrap ${sizeClass === 'avatar-lg' ? 'avatar-wrap-lg' : ''}`}>
                <div className={sizeClass}>{username?.[0]?.toUpperCase() || '?'}</div>
                <span className={`status-dot ${dot.cls}`} title={dot.title} />
            </div>
        );
    };

    const fetchUsers = async () => {
        setLoading(true);
        try {
            const data = await api.getUsers();
            setUsers(data);
        } catch {
            showToast('Khong the tai danh sach user', 'error');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => { fetchUsers(); }, []);

    const showToast = (msg, type = 'success') => {
        setToast({ msg, type });
        setTimeout(() => setToast(null), 3000);
    };

    const filtered = users.filter(u => {
        const matchSearch = u.username.toLowerCase().includes(search.toLowerCase()) ||
            u.email.toLowerCase().includes(search.toLowerCase());
        const matchStatus = filterStatus === 'ALL' || u.status === filterStatus;
        const matchRole = filterRole === 'ALL' || u.role === filterRole;
        return matchSearch && matchStatus && matchRole;
    });

    const handleDelete = async (id) => {
        const { ok, data } = await api.deleteUser(id);
        if (ok) { showToast(data.message); fetchUsers(); }
        else showToast(data.message, 'error');
        setConfirmDel(null);
    };

    const handleUnlock = async (id) => {
        const { ok, data } = await api.unlockUser(id);
        if (ok) { showToast(data.message); fetchUsers(); }
        else showToast(data.message, 'error');
        setConfirmUnlock(null);
    };

    const handleResetDatabase = async () => {
        setResetting(true);
        try {
            const { ok, data } = await api.resetDatabase();
            if (ok) {
                setShowAdd(false);
                setEditUser(null);
                setDetailUser(null);
                setConfirmDel(null);
                setConfirmUnlock(null);
                showToast(data.message);
                await fetchUsers();
            } else {
                showToast(data.message, 'error');
            }
        } catch {
            showToast('Khong the reset database', 'error');
        } finally {
            setResetting(false);
            setConfirmReset(false);
        }
    };

    return (
        <div className="dashboard">
            <aside className="sidebar">
                <nav className="sidebar-nav">
                    <a className="nav-item active">
                        <svg viewBox="0 0 20 20" fill="currentColor">
                            <path d="M9 6a3 3 0 11-6 0 3 3 0 016 0zM17 6a3 3 0 11-6 0 3 3 0 016 0zM12.93 17c.046-.327.07-.66.07-1a6.97 6.97 0 00-1.5-4.33A5 5 0 0119 16v1h-6.07zM6 11a5 5 0 015 5v1H1v-1a5 5 0 015-5z" />
                        </svg>
                        Quan ly nguoi dung
                    </a>
                </nav>
            </aside>

            <main className="main-content">
                <div className="page-header">
                    <div>
                        <h1>Danh sach tai khoan</h1>
                        <p className="page-sub">{users.length} tai khoan trong he thong</p>
                    </div>
                    <div className="header-actions">
                        {isAdmin && (
                            <button className="btn-primary btn-danger" onClick={() => setConfirmReset(true)} disabled={resetting}>
                                <svg viewBox="0 0 20 20" fill="currentColor">
                                    <path fillRule="evenodd" d="M4 4a1 1 0 011-1h10a1 1 0 01.894 1.447l-1 2A1 1 0 0114 7H6a1 1 0 01-.894-.553l-1-2A1 1 0 014 4zm2 5a1 1 0 011 1v4a1 1 0 102 0v-4a1 1 0 112 0v4a1 1 0 102 0v-4a1 1 0 112 0v4a3 3 0 11-6 0 3 3 0 11-6 0v-4a1 1 0 011-1z" clipRule="evenodd" />
                                </svg>
                                {resetting ? 'Dang reset...' : 'Reset database'}
                            </button>
                        )}
                        {isAdmin && (
                            <button className="btn-primary" onClick={() => setShowAdd(true)}>
                                <svg viewBox="0 0 20 20" fill="currentColor">
                                    <path fillRule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clipRule="evenodd" />
                                </svg>
                                Them tai khoan
                            </button>
                        )}
                        <div className="header-user-badge">
                            {renderAvatar(me?.username, currentUser?.status, 'avatar')}
                            <div className="header-user-text">
                                <p className="sidebar-username">{me?.username}</p>
                                <p className="sidebar-role">{me?.role}</p>
                            </div>
                            <button
                                className="btn-logout"
                                onClick={() => {
                                    if (currentUser) setEditUser(currentUser);
                                }}
                                title="Cap nhat thong tin cua ban"
                            >
                                <svg viewBox="0 0 20 20" fill="currentColor">
                                    <path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.379-2.83-2.828z" />
                                </svg>
                            </button>
                            <button className="btn-logout" onClick={logout} title="Dang xuat">
                                <svg viewBox="0 0 20 20" fill="currentColor">
                                    <path fillRule="evenodd" d="M3 3a1 1 0 00-1 1v12a1 1 0 102 0V4a1 1 0 00-1-1zm10.293 9.293a1 1 0 001.414 1.414l3-3a1 1 0 000-1.414l-3-3a1 1 0 10-1.414 1.414L14.586 9H7a1 1 0 100 2h7.586l-1.293 1.293z" clipRule="evenodd" />
                                </svg>
                            </button>
                        </div>
                    </div>
                </div>

                <div className="filters-bar">
                    <div className="search-box">
                        <svg viewBox="0 0 20 20" fill="currentColor">
                            <path fillRule="evenodd" d="M8 4a4 4 0 100 8 4 4 0 000-8zM2 8a6 6 0 1110.89 3.476l4.817 4.817a1 1 0 01-1.414 1.414l-4.816-4.816A6 6 0 012 8z" clipRule="evenodd" />
                        </svg>
                        <input
                            type="text"
                            placeholder="Tim username, email..."
                            value={search}
                            onChange={e => setSearch(e.target.value)}
                        />
                    </div>
                    <select value={filterStatus} onChange={e => setFilterStatus(e.target.value)}>
                        <option value="ALL">Tat ca trang thai</option>
                        <option value="ACT">Hoat dong</option>
                        <option value="TEMP_LOCK">Tam khoa</option>
                    </select>
                    <select value={filterRole} onChange={e => setFilterRole(e.target.value)}>
                        <option value="ALL">Tat ca role</option>
                        <option value="ADMIN">Admin</option>
                        <option value="USER">User</option>
                        <option value="REPORT">Report</option>
                    </select>
                </div>

                {loading ? (
                    <div className="loading-state">
                        <div className="spinner-lg" />
                        <p>Dang tai...</p>
                    </div>
                ) : (
                    <div className="table-wrap">
                        <table className="data-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Ten dang nhap</th>
                                    <th>Email</th>
                                    <th>Role</th>
                                    <th>Trang thai</th>
                                    {isAdmin && <th>Login sai</th>}
                                    {isAdmin && <th>Ngay tao</th>}
                                    {isAdmin && <th>Cap nhat moi nhat</th>}
                                    {isAdmin && <th>Lan login cuoi</th>}
                                    <th>Hanh dong</th>
                                </tr>
                            </thead>
                            <tbody>
                                {filtered.length === 0 ? (
                                    <tr><td colSpan={isAdmin ? 10 : 6} className="empty-row">Khong co du lieu</td></tr>
                                ) : filtered.map(u => (
                                    <tr key={u.id}>
                                        <td className="td-id">{u.id}</td>
                                        <td>
                                            <div className="user-cell">
                                                {renderAvatar(u.username, u.status)}
                                                <span>{u.username}</span>
                                            </div>
                                        </td>
                                        <td className="td-email">{u.email}</td>
                                        <td>
                                            <span className={`role-badge ${ROLE_LABEL[u.role]?.cls}`}>
                                                {ROLE_LABEL[u.role]?.text || u.role}
                                            </span>
                                        </td>
                                        <td>
                                            <span className={`status-badge ${STATUS_LABEL[u.status]?.cls}`}>
                                                {STATUS_LABEL[u.status]?.text || u.status}
                                            </span>
                                        </td>
                                        {isAdmin && (
                                            <td>
                                                <span className={u.counterLogin > 0 ? 'counter-warn' : 'counter-ok'}>
                                                    {u.counterLogin}/5
                                                </span>
                                            </td>
                                        )}
                                        {isAdmin && <td className="td-date">{u.createdDate || '-'}</td>}
                                        {isAdmin && <td className="td-date">{u.updatedDate || '-'}</td>}
                                        {isAdmin && <td className="td-date">{u.lastLoginDate || '-'}</td>}
                                        <td>
                                            <div className="action-btns">
                                                <button className="btn-icon btn-view" onClick={() => setDetailUser(u)} title="Chi tiet">
                                                    <svg viewBox="0 0 20 20" fill="currentColor"><path d="M10 12a2 2 0 100-4 2 2 0 000 4z" /><path fillRule="evenodd" d="M.458 10C1.732 5.943 5.522 3 10 3s8.268 2.943 9.542 7c-1.274 4.057-5.064 7-9.542 7S1.732 14.057.458 10zM14 10a4 4 0 11-8 0 4 4 0 018 0z" clipRule="evenodd" /></svg>
                                                </button>
                                                {isAdmin && (
                                                    <button className="btn-icon btn-edit" onClick={() => setEditUser(u)} title="Chinh sua">
                                                        <svg viewBox="0 0 20 20" fill="currentColor"><path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.379-2.83-2.828z" /></svg>
                                                    </button>
                                                )}
                                                {isAdmin && (
                                                    <>
                                                        {u.status === 'TEMP_LOCK' && (
                                                            <button className="btn-icon btn-unlock" onClick={() => setConfirmUnlock(u)} title="Mo khoa">
                                                                <svg viewBox="0 0 20 20" fill="currentColor"><path d="M10 2a5 5 0 00-5 5v2a2 2 0 00-2 2v5a2 2 0 002 2h10a2 2 0 002-2v-5a2 2 0 00-2-2H7V7a3 3 0 015.905-.75 1 1 0 001.937-.5A5.002 5.002 0 0010 2z" /></svg>
                                                            </button>
                                                        )}
                                                        <button className="btn-icon btn-del" onClick={() => setConfirmDel(u)} title="Xoa">
                                                            <svg viewBox="0 0 20 20" fill="currentColor"><path fillRule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clipRule="evenodd" /></svg>
                                                        </button>
                                                    </>
                                                )}
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </main>

            {showAdd && <UserFormModal onClose={() => setShowAdd(false)} onSaved={(message) => { setShowAdd(false); fetchUsers(); showToast(message || 'Tao tai khoan thanh cong'); }} />}
            {editUser && <UserFormModal user={editUser} onClose={() => setEditUser(null)} onSaved={() => { setEditUser(null); fetchUsers(); showToast('Cap nhat thanh cong'); }} />}
            {detailUser && <UserDetailModal user={detailUser} isAdmin={isAdmin} onClose={() => setDetailUser(null)} />}
            {confirmDel && <ConfirmDialog title="Xoa tai khoan" message={`Xoa tai khoan "${confirmDel.username}"?`} type="danger" onConfirm={() => handleDelete(confirmDel.id)} onCancel={() => setConfirmDel(null)} />}
            {confirmUnlock && <ConfirmDialog title="Mo khoa" message={`Mo khoa tai khoan "${confirmUnlock.username}"?`} type="success" onConfirm={() => handleUnlock(confirmUnlock.id)} onCancel={() => setConfirmUnlock(null)} />}
            {confirmReset && <ConfirmDialog title="Reset database" message="Xoa toan bo user hien tai va tao lai 3 tai khoan mac dinh?" type="danger" onConfirm={handleResetDatabase} onCancel={() => setConfirmReset(false)} />}

            {toast && <div className={`toast toast-${toast.type}`}>{toast.type === 'success' ? 'OK' : 'ERR'} {toast.msg}</div>}
        </div>
    );
}
