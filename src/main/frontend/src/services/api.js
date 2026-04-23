// Khi dev: Vite proxy /api -> http://localhost:8080
// Khi production: cùng origin với Spring Boot
const BASE = `${import.meta.env.BASE_URL}api`;

const api = {
    login: async (username, password) => {
        const res = await fetch(`${BASE}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password }),
        });
        const data = await res.json();
        return { ok: res.ok, data };
    },

    getUsers: async () => {
        const res = await fetch(`${BASE}/users`);
        if (!res.ok) throw new Error('Failed to fetch users');
        return res.json();
    },

    getUserById: async (id) => {
        const res = await fetch(`${BASE}/users/${id}`);
        return res.json();
    },

    addUser: async (payload) => {
        const res = await fetch(`${BASE}/users`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload),
        });
        return { ok: res.ok, data: await res.json() };
    },

    editUser: async (id, payload) => {
        const res = await fetch(`${BASE}/users/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload),
        });
        return { ok: res.ok, data: await res.json() };
    },

    deleteUser: async (id) => {
        const res = await fetch(`${BASE}/users/${id}`, { method: 'DELETE' });
        return { ok: res.ok, data: await res.json() };
    },

    unlockUser: async (id) => {
        const res = await fetch(`${BASE}/users/${id}/unlock`, { method: 'PATCH' });
        return { ok: res.ok, data: await res.json() };
    },

    resetDatabase: async () => {
        const res = await fetch(`${BASE}/admin/reset`, { method: 'POST' });
        return { ok: res.ok, data: await res.json() };
    },
};

export default api;
