/**
 * API 接口层
 * 封装所有后端 API 调用，统一错误处理
 */
var API = {
    BASE: '/api',

    // 通用请求头
    headers() {
        return { 'Content-Type': 'application/json' };
    },

    // 通用请求封装
    async request(method, path, data) {
        const url = `${this.BASE}${path}`;
        const opts = {
            method,
            headers: this.headers(),
        };
        if (data && method !== 'GET') {
            opts.body = JSON.stringify(data);
        }
        try {
            const resp = await fetch(url, opts);
            const json = await resp.json();
            if (json.code === 200) return json.data;
            throw new Error(json.message || '请求失败');
        } catch (err) {
            if (err.name === 'TypeError') {
                throw new Error('网络连接失败，请确保后端服务已启动');
            }
            throw err;
        }
    },

    get(path) { return this.request('GET', path); },
    post(path, data) { return this.request('POST', path, data); },
    put(path, data) { return this.request('PUT', path, data); },
    del(path) { return this.request('DELETE', path); },

    // ===== 认证模块 =====
    auth: {
        login(username, password) {
            return API.post('/auth/login', { username, password });
        },
        register(username, password, nickname) {
            return API.post('/auth/register', { username, password, nickname });
        },
        verify(token) {
            return API.get(`/auth/verify?token=${encodeURIComponent(token)}`);
        }
    },

    // ===== 用户模块 =====
    user: {
        info(userId) { return API.get(`/user/${userId}`); },
        update(userId, data) { return API.put(`/user/${userId}`, data); }
    },

    // ===== 衣柜模块 =====
    wardrobe: {
        list(userId, categoryId, season) {
            let path = `/wardrobe/${userId}`;
            const params = [];
            if (categoryId) params.push(`categoryId=${categoryId}`);
            if (season) params.push(`season=${season}`);
            if (params.length) path += '?' + params.join('&');
            return API.get(path);
        },
        detail(clothingId) { return API.get(`/wardrobe/item/${clothingId}`); },
        add(userId, data) { return API.post(`/wardrobe/${userId}`, data); },
        update(clothingId, data) { return API.put(`/wardrobe/item/${clothingId}`, data); },
        delete(clothingId) { return API.del(`/wardrobe/item/${clothingId}`); },
        wear(clothingId) { return API.post(`/wardrobe/item/${clothingId}/wear`); },
        byCategory(userId) { return API.get(`/wardrobe/${userId}/by-category`); }
    },

    // ===== 体质偏好模块 =====
    body: {
        saveProfile(userId, data) { return API.post(`/body/profile/${userId}`, data); },
        latestProfile(userId) { return API.get(`/body/profile/${userId}/latest`); },
        history(userId) { return API.get(`/body/profile/${userId}/history`); },
        savePreference(userId, data) { return API.post(`/body/preference/${userId}`, data); },
        preference(userId) { return API.get(`/body/preference/${userId}`); }
    },

    // ===== 天气模块 =====
    weather: {
        get(cityId) { return API.get(`/weather/${cityId || '101010100'}`); }
    },

    // ===== 推荐模块 =====
    recommend: {
        get(userId, data) { return API.post(`/recommend/${userId}`, data); },
        ruleOnly(userId, data) { return API.post(`/recommend/${userId}/rule-only`, data); },
        feedback(data) { return API.post('/recommend/feedback', data); }
    },

    // ===== 时尚资讯 =====
    fashion: {
        list(sourceType, page = 1, size = 20) {
            let path = `/fashion/news?page=${page}&pageSize=${size}`;
            if (sourceType) path += `&sourceType=${sourceType}`;
            return API.get(path);
        },
        detail(newsId) { return API.get(`/fashion/news/${newsId}`); },
        recommended(limit = 5) { return API.get(`/fashion/recommended?limit=${limit}`); }
    },

    // ===== 用户记忆 =====
    memory: {
        preferences(userId) { return API.get(`/memory/preferences/${userId}`); },
        timeline(userId) { return API.get(`/memory/timeline/${userId}`); }
    },

    // ===== 社区 =====
    community: {
        posts(tag, page, userId) {
            let path = `/community/posts?userId=${userId}&page=${page}&pageSize=20`;
            if (tag) path += `&tag=${encodeURIComponent(tag)}`;
            return API.get(path);
        },
        feed(userId, page) { return API.get(`/community/feed?userId=${userId}&page=${page}&pageSize=20`); },
        my(userId, page) { return API.get(`/community/my/${userId}?page=${page}`); },
        myFavorites(userId, page) { return API.get(`/community/my/favorites/${userId}?page=${page}`); },
        detail(postId, userId) { return API.get(`/community/post/${postId}?userId=${userId}`); },
        create(userId, data) { return API.post(`/community/post/${userId}`, data); },
        delete(postId, userId) { return API.del(`/community/post/${postId}?userId=${userId}`); },
        like(postId, userId) { return API.post(`/community/post/${postId}/like?userId=${userId}`); },
        favorite(postId, userId) { return API.post(`/community/post/${postId}/favorite?userId=${userId}`); },
        comments(postId, userId) { return API.get(`/community/post/${postId}/comments?userId=${userId}`); },
        addComment(postId, userId, data) { return API.post(`/community/post/${postId}/comment?userId=${userId}`, data); },
        deleteComment(commentId, userId) { return API.del(`/community/comment/${commentId}?userId=${userId}`); },
        tags() { return API.get('/community/tags'); }
    },

    // ===== 文件上传 =====
    upload: {
        async image(file, type = 'clothes') {
            const formData = new FormData();
            formData.append('file', file);
            formData.append('type', type);
            const resp = await fetch(`${API.BASE}/upload/image`, {
                method: 'POST',
                body: formData
            });
            const json = await resp.json();
            if (json.code === 200) return json.data;
            throw new Error(json.message || '上传失败');
        },
        delete(url) { return API.del(`/upload/image?url=${encodeURIComponent(url)}`); }
    }
};
