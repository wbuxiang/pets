import {createRouter, createWebHistory} from 'vue-router';

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue'),
        meta: {title: '登录', public: true}
    },
    {
        path: '/',
        component: () => import('@/views/Layout.vue'),
        redirect: '/dashboard',
        children: [
            {
                path: 'dashboard',
                name: 'Dashboard',
                component: () => import('@/views/Dashboard.vue'),
                meta: {title: '数据看板'}
            },
            {
                path: 'users',
                name: 'Users',
                component: () => import('@/views/Users.vue'),
                meta: {title: '用户管理'}
            },
            {
                path: 'merchants',
                name: 'Merchants',
                component: () => import('@/views/Merchants.vue'),
                meta: {title: '商家审核'}
            }
        ]
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

router.beforeEach((to, from, next) => {
    document.title = to.meta?.title ? `PetBoard Admin - ${to.meta.title}` : 'PetBoard Admin';
    const token = localStorage.getItem('adminToken');

    if (!to.meta?.public && !token) {
        next('/login');
        return;
    }

    if (to.path === '/login' && token) {
        next('/dashboard');
        return;
    }

    next();
});

export default router;
