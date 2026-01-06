// API Base URL
const API_BASE = '/api';

// JWT Token Management
const TokenManager = {
    getToken: () => {
        return localStorage.getItem('jwt_token');
    },
    
    setToken: (token) => {
        if (token) {
            localStorage.setItem('jwt_token', token);
        }
    },
    
    removeToken: () => {
        localStorage.removeItem('jwt_token');
    },
    
    getAuthHeaders: () => {
        const token = TokenManager.getToken();
        return {
            'Content-Type': 'application/json',
            'Authorization': token ? `Bearer ${token}` : ''
        };
    }
};

// User API
const UserAPI = {
    signup: async (name, email, password) => {
        const response = await fetch(`${API_BASE}/sign`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ name, email, password })
        });
        const result = await response.json();
        if (result.success && result.token) {
            TokenManager.setToken(result.token);
        }
        return result;
    },
    
    login: async (email, password) => {
        const response = await fetch(`${API_BASE}/log`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ email, password })
        });
        const result = await response.json();
        if (result.success && result.token) {
            TokenManager.setToken(result.token);
        }
        return result;
    },
    
    logout: async () => {
        TokenManager.removeToken();
        const response = await fetch(`${API_BASE}/logout`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getDashboard: async () => {
        const response = await fetch(`${API_BASE}/dashboard`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        if (response.status === 401) {
            TokenManager.removeToken();
        }
        return await response.json();
    },
    
    getUserTickets: async () => {
        const response = await fetch(`${API_BASE}/user-ticket`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        if (response.status === 401) {
            TokenManager.removeToken();
        }
        return await response.json();
    },
    
    submitContact: async (name, email, subject, message) => {
        const response = await fetch(`${API_BASE}/submit-contact`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ name, email, subject, message })
        });
        return await response.json();
    }
};

// Bus API
const BusAPI = {
    getAll: async () => {
        const response = await fetch(`${API_BASE}/bus`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getById: async (id) => {
        const response = await fetch(`${API_BASE}/bus/${id}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getAvailableSeats: async (id) => {
        const response = await fetch(`${API_BASE}/bus/seat/${id}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    search: async (from, to, date) => {
        const response = await fetch(`${API_BASE}/bus/search?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}&date=${encodeURIComponent(date)}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    book: async (passengers) => {
        const response = await fetch(`${API_BASE}/bus/book`, {
            method: 'POST',
            headers: TokenManager.getAuthHeaders(),
            body: JSON.stringify(passengers)
        });
        if (response.status === 401) {
            TokenManager.removeToken();
            throw new Error('Unauthorized');
        }
        return await response.text();
    }
};

// Train API
const TrainAPI = {
    getAll: async () => {
        const response = await fetch(`${API_BASE}/train`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    search: async (from, to, date) => {
        const response = await fetch(`${API_BASE}/train/search?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}&date=${encodeURIComponent(date)}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getCoaches: async (trainId) => {
        const response = await fetch(`${API_BASE}/train/${trainId}/coaches`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getCoachPrice: async (trainId, coachName) => {
        const response = await fetch(`${API_BASE}/train/${trainId}/coach/${encodeURIComponent(coachName)}/price`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    book: async (trainId, coachName, ticketCount, passengers) => {
        const response = await fetch(`${API_BASE}/train/book/${trainId}/${encodeURIComponent(coachName)}/${ticketCount}`, {
            method: 'POST',
            headers: TokenManager.getAuthHeaders(),
            body: JSON.stringify({ passengers })
        });
        if (response.status === 401) {
            TokenManager.removeToken();
            throw new Error('Unauthorized');
        }
        return await response.text();
    }
};

// Movie API
const MovieAPI = {
    getAll: async () => {
        const response = await fetch(`${API_BASE}/movie`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getById: async (id) => {
        const response = await fetch(`${API_BASE}/movie/${id}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getShows: async (id) => {
        const response = await fetch(`${API_BASE}/movie/${id}/shows`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getSeating: async (movieName, showTime, showDate, theatre) => {
        const params = new URLSearchParams({
            movieName,
            showTime,
            showDate,
            theatre
        });
        const response = await fetch(`${API_BASE}/movie/seating?${params}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    book: async (movieName, date, time, seats, row) => {
        const response = await fetch(`${API_BASE}/movie/order`, {
            method: 'POST',
            headers: TokenManager.getAuthHeaders(),
            body: JSON.stringify({ movieName, date, time, seats, row })
        });
        if (response.status === 401) {
            TokenManager.removeToken();
            throw new Error('Unauthorized');
        }
        return await response.json();
    }
};

// Payment API
const PaymentAPI = {
    getSuccessDetails: async (orderId) => {
        const response = await fetch(`${API_BASE}/payment/success?order_id=${orderId}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getFailedDetails: async () => {
        const response = await fetch(`${API_BASE}/payment/failed`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    }
};

// Ticket API
const TicketAPI = {
    getBusSeats: async (id) => {
        const response = await fetch(`/api/ticket/seats/${id}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    },
    
    getTrain: async (trainId) => {
        const response = await fetch(`/api/ticket/train/${trainId}`, {
            method: 'GET',
            headers: TokenManager.getAuthHeaders()
        });
        return await response.json();
    }
};


