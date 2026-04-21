import {createRouter, createWebHistory} from 'vue-router';

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue'),
        meta: {title: '登录'}
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/Register.vue'),
        meta: {title: '注册'}
    },
    {
        path: '/',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: {title: '首页', requiresAuth: true}
    },
    {
        path: '/board',
        name: 'Board',
        component: () => import('@/views/Board.vue'),
        meta: {title: '寄养看板', requiresAuth: true}
    },
    {
        path: '/order',
        name: 'Order',
        component: () => import('@/views/Order.vue'),
        meta: {title: '我的订单', requiresAuth: true}
    },
    {
        path: '/my',
        name: 'My',
        component: () => import('@/views/My.vue'),
        meta: {title: '我的', requiresAuth: true}
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

// 路由守卫：检查登录状态
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token');
    if (to.meta.requiresAuth && !token) {
        next('/login');
    } else {
        next();
    }
});

export default router;
